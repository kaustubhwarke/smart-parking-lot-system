# 🔭 High-Level Design (HLD) — Smart Parking Lot System

## System Overview

The Smart Parking Lot System is a **RESTful backend service** that manages a multi-floor parking lot. It handles vehicle entry/exit, real-time spot availability, and automated fee calculation.

---

## High-Level Component Diagram

```
                        ┌─────────────┐
                        │   Client    │
                        │ (Mobile App │
                        │  Web / API) │
                        └──────┬──────┘
                               │ HTTPS REST
                        ┌──────▼──────────────────────────────────┐
                        │         Smart Parking API Server        │
                        │            (Spring Boot 3.2.5)          │
                        │                                         │
                        │  ┌──────────┐    ┌──────────────────┐  │
                        │  │ Swagger  │    │ TraceLoggingFilter│  │
                        │  │   UI     │    │  (MDC tracing)   │  │
                        │  └──────────┘    └──────────────────┘  │
                        │                                         │
                        │  ┌──────────────────────────────────┐  │
                        │  │         REST Controllers          │  │
                        │  │  ParkingController                │  │
                        │  │  VehicleController                │  │
                        │  └────────────────┬─────────────────┘  │
                        │                   │                     │
                        │  ┌────────────────▼─────────────────┐  │
                        │  │         Service Layer             │  │
                        │  │  ParkingServiceImpl               │  │
                        │  │  VehicleServiceImpl               │  │
                        │  └──────┬──────────────┬────────────┘  │
                        │         │              │               │
                        │  ┌──────▼──────┐ ┌────▼────────────┐  │
                        │  │ Repository  │ │ Strategy Layer  │  │
                        │  │   Layer     │ │                 │  │
                        │  │ JPA Repos   │ │ SpotAllocation  │  │
                        │  └──────┬──────┘ │ FeeCalculation  │  │
                        │         │        └─────────────────┘  │
                        │  ┌──────▼──────┐                      │
                        │  │  H2 In-Mem  │                      │
                        │  │  Database   │                      │
                        │  └─────────────┘                      │
                        └─────────────────────────────────────────┘
```

---

## Key Functional Flows

### 1. Vehicle Check-In
1. Client sends `POST /api/v1/parking/checkin` with `{ licensePlate, ownerName, vehicleType }`
2. System checks if vehicle already has an active ticket → returns 409 if yes
3. System auto-creates or reuses vehicle record
4. Spot allocation strategy finds the nearest available spot for the vehicle type
5. Spot is marked **OCCUPIED**, parking ticket is created with **ACTIVE** status
6. Returns ticket details including spot number, floor, entry time

### 2. Vehicle Check-Out
1. Client sends `POST /api/v1/parking/checkout/{ticketId}`
2. System validates ticket exists and is **ACTIVE**
3. Fee calculator computes charge: `ceil(duration in hours) × rate/hr` (min 1hr)
4. Ticket updated: exitTime, fee, status = **CLOSED**
5. Spot status reset to **AVAILABLE**
6. Returns full ticket with fee breakdown

### 3. Real-Time Spot Availability
- `GET /api/v1/parking/spots?available=true` — all available spots
- `GET /api/v1/parking/spots?type=MEDIUM&available=true` — filtered by type
- Every check-in/check-out transaction keeps availability in sync (same DB transaction)

---

## Parking Rules

| Vehicle Type | Eligible Spot Types (in priority order) | Rate/Hour |
|---|---|---|
| MOTORCYCLE | SMALL → MEDIUM → LARGE | $1.00 |
| CAR | MEDIUM → LARGE | $2.00 |
| BUS | LARGE only | $5.00 |

- **Minimum charge:** 1 hour
- **Billing:** Ceiling (e.g., 1 hr 10 min = 2 hrs)

---

## Parking Lot Layout

```
       Floor 1              Floor 2              Floor 3
  ┌────────────────┐   ┌────────────────┐   ┌────────────────┐
  │ S01..S10 (×10) │   │ S01..S10 (×10) │   │ S01..S10 (×10) │  ← SMALL
  │ M01..M20 (×20) │   │ M01..M20 (×20) │   │ M01..M20 (×20) │  ← MEDIUM
  │ L01..L05  (×5) │   │ L01..L05  (×5) │   │ L01..L05  (×5) │  ← LARGE
  └────────────────┘   └────────────────┘   └────────────────┘
        35 spots              35 spots              35 spots
                        TOTAL: 105 spots
```

---

## API Endpoints Summary

| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/v1/parking/checkin` | Vehicle check-in | 201 |
| `POST` | `/api/v1/parking/checkout/{ticketId}` | Vehicle check-out with fee | 200 |
| `GET` | `/api/v1/parking/ticket/{ticketId}` | Get ticket by ID | 200 |
| `GET` | `/api/v1/parking/tickets/active` | List all active tickets | 200 |
| `GET` | `/api/v1/parking/spots` | List spots (filters: type, available) | 200 |
| `POST` | `/api/v1/vehicles` | Register vehicle | 201 |
| `GET` | `/api/v1/vehicles/{licensePlate}` | Get vehicle by plate | 200 |
| `GET` | `/api/v1/vehicles` | List all vehicles | 200 |

---

## Non-Functional Requirements

| Concern | Solution |
|---|---|
| Concurrency / Double-booking | `@Version` on `ParkingSpot` (Hibernate optimistic locking) |
| Observability | MDC-based traceId/spanId in every log line + response headers |
| Extensibility | Strategy pattern: new vehicle types / pricing requires only new strategy class |
| Error safety | `GlobalExceptionHandler` returns structured errors; never exposes stack traces |
| Data integrity | `@Transactional` on all write operations; spot+ticket updated atomically |

