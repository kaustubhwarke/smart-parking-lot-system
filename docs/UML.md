# 📐 UML Diagrams — Smart Parking Lot System

## 1. Entity Relationship Diagram (ERD)

```
┌───────────────────────┐          ┌──────────────────────────┐
│        Vehicle        │          │       ParkingTicket       │
├───────────────────────┤          ├──────────────────────────┤
│ PK  id: String(UUID)  │◄────────┤ FK  vehicle_id            │
│     licensePlate      │  1   N  │ PK  id: String(UUID)      │
│     ownerName         │          │ FK  spot_id               │
│     vehicleType (enum)│          │     entryTime             │
│     createdAt         │          │     exitTime              │
│     updatedAt         │          │     fee                   │
└───────────────────────┘          │     ticketStatus (enum)   │
                                   │     createdAt             │
┌───────────────────────┐          └────────────┬─────────────┘
│      ParkingSpot      │                       │
├───────────────────────┤                       │ N
│ PK  id: String(UUID)  │◄──────────────────────┘ 1
│     spotNumber        │
│     floorNumber       │
│     spotType (enum)   │
│     spotStatus (enum) │
│     version (OL)      │
└───────────────────────┘

Relationships:
  Vehicle      1 ──── N  ParkingTicket  (one vehicle, many historical tickets)
  ParkingSpot  1 ──── N  ParkingTicket  (one spot, many tickets over time)
```

---

## 2. Class Diagram — Core Domain

```
«interface»                          «interface»
SpotAllocationStrategy               FeeCalculationStrategy
─────────────────────                ──────────────────────
+ allocate(VehicleType)              + calculate(entry, exit)
       : Optional<ParkingSpot>               : BigDecimal
         ▲                                     ▲ ▲ ▲
         │                            ┌────────┘ │ └────────┐
         │                    Motorcycle  Car         Bus
NearestAvailable               FeeStrategy  FeeStrategy  FeeStrategy
SpotStrategy                  ($1/hr)    ($2/hr)    ($5/hr)
─────────────────
- spotRepository
+ allocate()                    FeeCalculatorFactory
                               ──────────────────────
                               - motorcycleStrategy
                               - carStrategy
                               - busStrategy
                               + getStrategy(VehicleType)
                                       : FeeCalculationStrategy

«interface»
ParkingService                    «interface»
──────────────                    VehicleService
+ checkIn(req)                    ──────────────
+ checkOut(id)                    + registerVehicle(req)
+ getTicket(id)                   + getByPlate(plate)
+ getActiveTickets()              + getAllVehicles()
+ getAllSpots(type, avail)
       ▲                                 ▲
       │                                 │
ParkingServiceImpl               VehicleServiceImpl
───────────────────              ─────────────────
- vehicleRepo                    - vehicleRepo
- spotRepo                       - vehicleMapper
- ticketRepo
- spotAllocationStrategy
- feeCalculatorFactory
- ticketMapper
- spotMapper
```

---

## 3. Sequence Diagram — Check-In

```
Client          TraceFilter      ParkingController   ParkingServiceImpl   DB
  │                 │                   │                    │              │
  │── POST /checkin ►│                   │                    │              │
  │                 │── generateTrace() │                    │              │
  │                 │── MDC.put(...)    │                    │              │
  │                 │── log "→ request" │                    │              │
  │                 │─── doFilter() ───►│                    │              │
  │                 │                   │── @Valid req ──────►│              │
  │                 │                   │                    │── existsByPlate+ACTIVE?──►│
  │                 │                   │                    │◄────── false ────────────│
  │                 │                   │                    │── findByPlate ───────────►│
  │                 │                   │                    │◄── Optional<Vehicle> ────│
  │                 │                   │                    │   (create if empty)       │
  │                 │                   │                    │── allocate(vehicleType) ─►│
  │                 │                   │                    │◄── ParkingSpot ───────────│
  │                 │                   │                    │── save spot (OCCUPIED) ──►│
  │                 │                   │                    │── save ticket (ACTIVE) ──►│
  │                 │                   │◄── ParkingTicketResponse ──│               │
  │                 │◄── 201 Created ───│                    │              │
  │◄── ApiResponse ─│                   │                    │              │
```

---

## 4. Sequence Diagram — Check-Out

```
Client          TraceFilter      ParkingController   ParkingServiceImpl   DB
  │                 │                   │                    │              │
  │─POST /checkout/{id}►│               │                    │              │
  │                 │── generateSpanId  │                    │              │
  │                 │─── doFilter() ───►│                    │              │
  │                 │                   │── checkOut(id) ───►│              │
  │                 │                   │                    │── findById ──►│
  │                 │                   │                    │◄── ParkingTicket ─────────│
  │                 │                   │                    │   validate ACTIVE         │
  │                 │                   │                    │── getStrategy(type)       │
  │                 │                   │                    │── calculate(entry, exit)  │
  │                 │                   │                    │── save ticket (CLOSED) ──►│
  │                 │                   │                    │── save spot (AVAILABLE) ──►│
  │                 │                   │◄── ParkingTicketResponse ──│               │
  │                 │◄─ 200 OK + fee ───│                    │              │
  │◄─ ApiResponse ──│                   │                    │              │
```

---

## 5. State Diagram — ParkingTicket

```
                    checkIn()
          ─────────────────────────►
[INITIAL]                             [ACTIVE]
                                          │
                                          │ checkOut()
                                          │ fee calculated
                                          ▼
                                       [CLOSED]
                                     (terminal state)
```

---

## 6. State Diagram — ParkingSpot

```
                  checkIn() assigns spot
[AVAILABLE] ──────────────────────────────► [OCCUPIED]
     ▲                                           │
     │            checkOut() frees spot          │
     └───────────────────────────────────────────┘
```

---

## 7. Package Dependency Diagram

```
filter ──────────────────────────────────────┐
                                             │
controller ──► service ──► repository ──► entity
                  │
                  ├──► strategy.spotallocation
                  ├──► strategy.fee
                  └──► mapper ──► dto

exception ◄── controller, service (throws)
exception ──► GlobalExceptionHandler (catches)

util (TraceContext, IdGenerator) ◄── filter, exception handler, controller
config ──► strategy (binds interface → impl), DataInitializer ──► repository
```

