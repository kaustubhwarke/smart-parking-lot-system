# 🏛️ Architecture — Smart Parking Lot System

## Overview

The Smart Parking Lot System is built as a **layered, domain-driven Spring Boot 3.2.5 monolith** following strict **Separation of Concerns** and **SOLID principles**. Each layer communicates only with adjacent layers through well-defined interfaces.

---

## Layered Architecture

```
┌─────────────────────────────────────────────────────┐
│                    CLIENT (HTTP)                    │
└─────────────────────┬───────────────────────────────┘
                      │ HTTP Requests
┌─────────────────────▼───────────────────────────────┐
│              FILTER LAYER                           │
│  TraceLoggingFilter                                 │
│  • Generates traceId (32-hex) + spanId (16-hex)     │
│  • Injects into MDC + ThreadLocal (TraceContext)    │
│  • Logs request/response with timing                │
└─────────────────────┬───────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────┐
│              CONTROLLER LAYER                       │
│  ParkingController  │  VehicleController            │
│  • Input validation (@Valid)                        │
│  • Wraps response in ApiResponse<T>                 │
│  • No business logic                               │
└─────────────────────┬───────────────────────────────┘
                      │ Calls service interfaces
┌─────────────────────▼───────────────────────────────┐
│              SERVICE LAYER                          │
│  ParkingServiceImpl  │  VehicleServiceImpl          │
│  • All business logic lives here                    │
│  • @Transactional boundaries                        │
│  • Uses strategies for spot allocation & fees       │
│  • Throws typed domain exceptions                   │
└──────────┬───────────────────┬──────────────────────┘
           │                   │
    ┌──────▼──────┐     ┌──────▼────────────────┐
    │  REPOSITORY │     │  STRATEGY LAYER        │
    │    LAYER    │     │                        │
    │  JPA repos  │     │  SpotAllocationStrategy│
    │  → H2 DB    │     │  FeeCalculationStrategy│
    └─────────────┘     │  FeeCalculatorFactory  │
                        └────────────────────────┘
```

---

## Tech Stack

| Component | Technology | Version |
|---|---|---|
| Language | Java | 17 |
| Framework | Spring Boot | 3.2.5 |
| REST | Spring Web MVC | 6.1.x |
| Persistence | Spring Data JPA + Hibernate | 6.4.x |
| Database | H2 In-Memory | Runtime |
| Validation | Jakarta Bean Validation | 3.x |
| Logging | SLF4J + Logback | bundled |
| Tracing | MDC + ThreadLocal | custom |
| API Docs | Springdoc OpenAPI 3 | 2.5.0 |
| Build | Apache Maven | 3.9.x |
| Boilerplate | Lombok | 1.18.x |

---

## Design Patterns Used

| Pattern | Where Applied | Purpose |
|---|---|---|
| **Strategy** | `SpotAllocationStrategy`, `FeeCalculationStrategy` | Swap spot-picking or pricing algorithms without touching service code |
| **Factory Method** | `FeeCalculatorFactory` | Decouples `VehicleType → FeeCalculationStrategy` lookup from business logic |
| **Repository** | All `*Repository` interfaces | Abstracts data access; service never speaks to JDBC directly |
| **Builder** | All DTOs, entities (Lombok) | Safe, readable object construction |
| **Template Method** | `OncePerRequestFilter` in `TraceLoggingFilter` | Guarantees filter executes exactly once per request |
| **DTO** | Request/Response objects | Never expose internal entities over HTTP |

---

## Cross-Cutting Concerns

### Tracing
Every HTTP request is tagged with:
- **`traceId`** — 32 lowercase hex characters (128-bit entropy), globally unique per request
- **`spanId`** — 16 lowercase hex characters (64-bit entropy), unique per filter invocation

Both are:
1. Written to SLF4J MDC → appear in every log line for that request
2. Returned as `X-Trace-Id` / `X-Span-Id` response headers
3. Included in all `ApiResponse` and `ErrorResponse` payloads

### Error Handling
`GlobalExceptionHandler` (`@RestControllerAdvice`) catches:
- Domain exceptions (`SmartParkingException` hierarchy) → typed HTTP codes
- Bean validation failures → 400 with field-level details
- Uncaught exceptions → 500 with safe generic message

### Optimistic Locking
`ParkingSpot` has a `@Version` field. If two concurrent requests try to occupy the same spot, Hibernate raises `OptimisticLockException`, preventing double-booking.

---

## Data Flow — Check-In

```
Client ──POST /api/v1/parking/checkin──►
    TraceLoggingFilter (generates traceId, spanId)
        ├── ParkingController.checkIn()
        │       ├── @Valid validates CheckInRequest
        │       └── ParkingService.checkIn()
        │               ├── Check: is vehicle already parked? (409 if yes)
        │               ├── Find or auto-create Vehicle record
        │               ├── SpotAllocationStrategy.allocate(vehicleType)
        │               │       └── NearestAvailableSpotStrategy
        │               │               └── query DB for AVAILABLE spots by priority
        │               ├── Mark ParkingSpot → OCCUPIED
        │               ├── Create ParkingTicket (ACTIVE, entryTime=now)
        │               └── Return ParkingTicketResponse
        └── ApiResponse<ParkingTicketResponse> (201 Created)
```

## Data Flow — Check-Out

```
Client ──POST /api/v1/parking/checkout/{ticketId}──►
    TraceLoggingFilter
        ├── ParkingController.checkOut()
        │       └── ParkingService.checkOut()
        │               ├── Load ParkingTicket (404 if not found)
        │               ├── Validate ACTIVE status (400 if already CLOSED)
        │               ├── FeeCalculatorFactory.getStrategy(vehicleType)
        │               │       └── strategy.calculate(entryTime, exitTime)
        │               │               └── ceil(minutes/60) × rate; min 1hr
        │               ├── Ticket: exitTime=now, fee=calculated, status=CLOSED
        │               ├── ParkingSpot: status=AVAILABLE
        │               └── Return ParkingTicketResponse (with fee)
        └── ApiResponse<ParkingTicketResponse> (200 OK)
```

