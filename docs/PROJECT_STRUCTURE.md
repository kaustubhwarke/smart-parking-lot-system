# 📁 Project Structure — Smart Parking Lot System

## Complete Hierarchy

```
smart-parking-lot-system/
│
├── docs/                                         ← Documentation
│   ├── PROJECT_STRUCTURE.md
│   ├── ARCHITECTURE.md
│   ├── HLD.md
│   ├── LLD.md
│   └── UML.md
│
├── src/
│   ├── main/
│   │   ├── java/com/smartparking/
│   │   │   │
│   │   │   ├── SmartParkingLotSystemApplication.java   ← Entry point (@SpringBootApplication)
│   │   │   │
│   │   │   ├── config/                                 ← Spring configuration beans
│   │   │   │   ├── AppConfig.java                      ← Strategy interface → impl bindings
│   │   │   │   ├── OpenApiConfig.java                  ← Swagger / OpenAPI 3 metadata
│   │   │   │   └── DataInitializer.java                ← Seed 105 parking spots on startup
│   │   │   │
│   │   │   ├── controller/                             ← REST layer (thin, delegates to services)
│   │   │   │   ├── ParkingController.java              ← /api/v1/parking/**
│   │   │   │   └── VehicleController.java              ← /api/v1/vehicles/**
│   │   │   │
│   │   │   ├── service/                                ← Business logic interfaces
│   │   │   │   ├── ParkingService.java
│   │   │   │   ├── VehicleService.java
│   │   │   │   └── impl/                              ← Concrete implementations
│   │   │   │       ├── ParkingServiceImpl.java
│   │   │   │       └── VehicleServiceImpl.java
│   │   │   │
│   │   │   ├── repository/                            ← Spring Data JPA repositories
│   │   │   │   ├── VehicleRepository.java
│   │   │   │   ├── ParkingSpotRepository.java
│   │   │   │   └── ParkingTicketRepository.java
│   │   │   │
│   │   │   ├── entity/                                ← JPA entities (DB tables)
│   │   │   │   ├── Vehicle.java
│   │   │   │   ├── ParkingSpot.java
│   │   │   │   └── ParkingTicket.java
│   │   │   │
│   │   │   ├── enums/                                 ← Domain enumerations
│   │   │   │   ├── VehicleType.java                   ← MOTORCYCLE | CAR | BUS
│   │   │   │   ├── SpotType.java                      ← SMALL | MEDIUM | LARGE
│   │   │   │   ├── SpotStatus.java                    ← AVAILABLE | OCCUPIED
│   │   │   │   └── TicketStatus.java                  ← ACTIVE | CLOSED
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   ├── request/                           ← Inbound payload objects
│   │   │   │   │   ├── CheckInRequest.java
│   │   │   │   │   └── VehicleRequest.java
│   │   │   │   └── response/                          ← Outbound payload objects
│   │   │   │       ├── ApiResponse.java               ← Generic success wrapper <T>
│   │   │   │       ├── ErrorResponse.java             ← Uniform error shape
│   │   │   │       ├── VehicleResponse.java
│   │   │   │       ├── ParkingSpotResponse.java
│   │   │   │       └── ParkingTicketResponse.java
│   │   │   │
│   │   │   ├── exception/                             ← Custom exceptions + global handler
│   │   │   │   ├── SmartParkingException.java         ← Base runtime exception
│   │   │   │   ├── ResourceNotFoundException.java     ← 404
│   │   │   │   ├── NoAvailableSpotException.java      ← 409 (no spot for vehicle type)
│   │   │   │   ├── VehicleAlreadyParkedException.java ← 409 (duplicate active ticket)
│   │   │   │   ├── DuplicateResourceException.java    ← 409 (duplicate registration)
│   │   │   │   ├── InvalidOperationException.java     ← 400 (e.g. double checkout)
│   │   │   │   └── GlobalExceptionHandler.java        ← @RestControllerAdvice
│   │   │   │
│   │   │   ├── mapper/                                ← Entity ↔ DTO conversion
│   │   │   │   ├── VehicleMapper.java
│   │   │   │   ├── ParkingTicketMapper.java
│   │   │   │   └── ParkingSpotMapper.java
│   │   │   │
│   │   │   ├── strategy/
│   │   │   │   ├── spotallocation/                    ← Spot allocation strategy pattern
│   │   │   │   │   ├── SpotAllocationStrategy.java    ← Interface
│   │   │   │   │   └── NearestAvailableSpotStrategy.java ← Default impl
│   │   │   │   └── fee/                               ← Fee calculation strategy pattern
│   │   │   │       ├── FeeCalculationStrategy.java    ← Interface
│   │   │   │       ├── MotorcycleFeeStrategy.java     ← $1.00/hr
│   │   │   │       ├── CarFeeStrategy.java            ← $2.00/hr
│   │   │   │       ├── BusFeeStrategy.java            ← $5.00/hr
│   │   │   │       └── FeeCalculatorFactory.java      ← Factory (VehicleType → Strategy)
│   │   │   │
│   │   │   ├── filter/
│   │   │   │   └── TraceLoggingFilter.java            ← Generates traceId(32)+spanId(16), MDC
│   │   │   │
│   │   │   └── util/
│   │   │       ├── TraceContext.java                  ← ThreadLocal traceId/spanId holder
│   │   │       └── IdGenerator.java                   ← SecureRandom hex ID generator
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/com/smartparking/
│           └── SmartParkingLotSystemApplicationTests.java
│
├── pom.xml                                            ← Maven build (Spring Boot 3.2.5)
├── .gitignore
└── README.md
```

## Package Responsibilities

| Package | Responsibility |
|---|---|
| `controller` | Accepts HTTP requests, validates input, delegates to services, returns `ApiResponse` |
| `service` | Interface definitions — contract layer |
| `service.impl` | Business logic: orchestrates entities, repositories, strategies |
| `repository` | Spring Data JPA — all DB access via interfaces |
| `entity` | JPA-mapped domain objects — schema source of truth |
| `enums` | Domain constants — type-safe value sets |
| `dto.request` | Validated inbound payloads (never expose entities) |
| `dto.response` | Outbound payloads (never expose entities) |
| `mapper` | Converts entities ↔ DTOs (no logic) |
| `strategy.spotallocation` | Strategy pattern for spot picking algorithm |
| `strategy.fee` | Strategy pattern for fee calculation per vehicle type |
| `exception` | Custom exceptions + centralized error handling |
| `filter` | Cross-cutting tracing concern (runs before all controllers) |
| `util` | Stateless helpers (ID generation, thread-local context) |
| `config` | Spring Bean wiring, OpenAPI docs, data seeding |

