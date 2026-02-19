# Lead Management System

A multi-tenant Lead Management System built with **Spring Boot 3.2.1** following **Hexagonal Architecture (Ports & Adapters)** and **Domain-Driven Design (DDD)** principles.

## 🎯 Project Overview

This project demonstrates a production-ready lead management system for automotive dealerships, featuring:
- Multi-tenant architecture (dealerId, tenantId, siteId)
- Lead scoring engine with configurable weighted rules
- State machine for lead lifecycle management
- Notification system with failover and rate limiting
- RESTful API with proper validation and error handling

---

## 🏗️ Architecture

### Hexagonal Architecture (Ports & Adapters)

```
┌─────────────────────────────────────────────────────────────────┐
│                     DRIVING ADAPTERS                            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │              REST Controllers (interfaces/rest)          │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────┬───────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────┐
│                    APPLICATION LAYER                            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  LeadApplicationService │ NotificationRouter             │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────┬───────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────┐
│                      DOMAIN LAYER                               │
│  ┌──────────────┐ ┌──────────────┐ ┌─────────────────────────┐ │
│  │ Lead Entity  │ │ Value Objects│ │   Scoring Engine        │ │
│  │ State Machine│ │ Email, Phone │ │   5 Weighted Rules      │ │
│  └──────────────┘ └──────────────┘ └─────────────────────────┘ │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │              PORTS (Interfaces)                          │   │
│  │  LeadPersistencePort │ NotificationPort │ RateLimiter    │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────┬───────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────┐
│                     DRIVEN ADAPTERS                             │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ InMemoryLeadRepository │ EmailAdapter │ SmsAdapter      │   │
│  │ InMemoryRateLimiter    │ PushAdapter                    │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🚀 How to Run

### Prerequisites
- Java 17 or higher
- Maven 3.9+

### Build & Run

```bash
# Navigate to project directory
cd lead-management

# Build the project
mvn clean compile

# Run tests
mvn test

# Run the application
mvn spring-boot:run
```

The application starts on **http://localhost:8080**

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/leads` | Create a new lead |
| GET | `/leads/{id}` | Get lead by ID |
| GET | `/leads` | List leads (filter by state) |
| GET | `/leads/top` | Get top scored leads |
| POST | `/leads/{id}/state` | Transition lead state |
| POST | `/leads/{id}/score` | Score a lead |
| POST | `/leads/{id}/notify` | Send notification |

### Headers
- `X-Dealer-Id` (required): Dealer identifier for multi-tenancy
- `X-Tenant-Id` (optional): Tenant identifier
- `X-Site-Id` (optional): Site identifier

### Example: Create a Lead

```bash
curl -X POST http://localhost:8080/leads \
  -H "Content-Type: application/json" \
  -H "X-Dealer-Id: dealer-123" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "5551234567",
    "source": "WEBSITE",
    "vehicleMake": "Toyota",
    "vehicleModel": "Camry",
    "vehicleYear": 2020,
    "tradeInValue": 15000
  }'
```

---

## 📚 Key Learnings

### 1. Hexagonal Architecture (Ports & Adapters)
- **Decoupling**: Domain logic is completely isolated from infrastructure concerns
- **Testability**: Easy to mock ports for unit testing without external dependencies
- **Flexibility**: Can swap adapters (e.g., change from in-memory to database) without touching domain code
- **Ports**: Interfaces defined in domain layer (what the domain needs)
- **Adapters**: Implementations in infrastructure layer (how it's provided)

### 2. Domain-Driven Design (DDD)
- **Value Objects**: Immutable objects like `Email`, `PhoneCoordinate`, `VehicleInterest` with self-validation
- **Entities**: `Lead` with identity and lifecycle behavior
- **Rich Domain Model**: Business logic in domain objects, not services (e.g., `Lead.transitionTo()`)
- **Ubiquitous Language**: Using terms like "Lead", "Score", "State" consistently

### 3. State Machine Pattern
- Lead lifecycle: `NEW → CONTACTED → QUALIFIED → CONVERTED/LOST`
- Validation of transitions in the enum itself (`LeadState.canTransitionTo()`)
- Terminal states that cannot transition further

### 4. Strategy Pattern for Scoring
- `ScoringRule` interface with multiple implementations
- Each rule has a weight for flexible scoring configuration
- Easy to add/remove rules without changing engine code

### 5. Failover Pattern for Notifications
- Multiple adapters tried in sequence
- If primary fails, automatically tries next adapter
- Rate limiting to prevent notification spam (3 per day per lead)

### 6. Lombok for Reducing Boilerplate
- `@Value` for immutable value objects
- `@Data` for mutable entities with getters/setters
- `@Builder` for fluent object construction
- `@RequiredArgsConstructor` for dependency injection

### 7. Spring Boot Best Practices
- Constructor injection (via `@RequiredArgsConstructor`)
- Validation with `@Valid` and Jakarta Bean Validation
- Global exception handling with `@ControllerAdvice`
- Proper logging with SLF4J

---

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with verbose output
mvn test -Dsurefire.reportFormat=plain
```

**Test Coverage**: 65 unit tests covering:
- Domain value objects (Email, Phone, VehicleInterest)
- Lead entity and state transitions
- Scoring rules and engine
- Notification router with failover
- Rate limiter

---

## 📁 Project Structure

```
src/main/java/com/tekion/crm/leads/
├── LeadManagementApplication.java      # Main entry point
├── domain/                             # Core business logic
│   ├── lead/                           # Lead aggregate
│   │   ├── Lead.java                   # Entity
│   │   ├── LeadState.java              # State enum with behavior
│   │   ├── LeadSource.java             # Source enum
│   │   ├── Email.java                  # Value object
│   │   ├── PhoneCoordinate.java        # Value object
│   │   └── VehicleInterest.java        # Value object
│   ├── notification/                   # Notification domain
│   ├── ports/                          # Port interfaces
│   └── scoring/                        # Scoring engine
│       ├── ScoringRule.java            # Interface
│       ├── LeadScoringEngine.java      # Engine
│       └── *Rule.java                  # 5 rule implementations
├── application/                        # Use cases / orchestration
│   ├── lead/                           # Lead use cases
│   └── notification/                   # Notification routing
├── infrastructure/                     # Driven adapters
│   ├── persistence/                    # Repository implementation
│   ├── notification/                   # Email, SMS, Push adapters
│   ├── ratelimit/                      # Rate limiter implementation
│   └── config/                         # Spring configuration
└── interfaces/                         # Driving adapters
    └── rest/                           # REST controllers
        ├── lead/                       # Lead endpoints
        └── error/                      # Error handling
```

---

## 🔧 Configuration

Application properties in `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

logging:
  level:
    com.tekion.crm.leads: DEBUG
```

---

## 🎓 Author

Built as a learning project to understand:
- Clean Architecture principles
- Hexagonal Architecture implementation
- Domain-Driven Design patterns
- Spring Boot best practices
- Test-Driven Development

# lead-management
