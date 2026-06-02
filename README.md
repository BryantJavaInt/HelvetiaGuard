# HelvetiaGuard

**Financial Risk & AML Monitoring Platform**

A portfolio project demonstrating professional-grade full-stack engineering for Swiss fintech, banking, and compliance roles.

---

## Overview

HelvetiaGuard is a modular monolith that ingests financial transactions, evaluates their risk in real time using an explainable rule engine, generates alerts for suspicious activity, and provides an analyst dashboard with a complete audit trail.

The project is intentionally scoped as a production-grade MVP — clean architecture, real tests, real Docker, real CI — without over-engineering or speculative features.

---

## Why HelvetiaGuard

The Swiss financial sector demands engineers who understand:

- **AML / compliance workflows** — alert triage, escalation, audit trails
- **Risk scoring transparency** — regulators require explainable decisions, not black boxes
- **Data integrity** — money values in `BigDecimal`, schema managed by Flyway, no `ddl-auto=create`
- **Stateless security** — JWT, BCrypt, no sessions
- **Operability** — health checks, Actuator, Swagger, Docker

---

## Key Features

| Feature | Implementation |
|---|---|
| Transaction ingestion | `POST /api/transactions` saves and immediately triggers risk evaluation |
| Explainable risk engine | 7 independent `RiskRule` implementations, each returning a score and an explanation text |
| Automatic alerting | HIGH and CRITICAL transactions create an `Alert` automatically |
| Alert workflow | Analysts can move alerts through `OPEN → IN_REVIEW → ESCALATED → CLOSED / FALSE_POSITIVE` |
| Full audit trail | Every state change writes an `AuditLog` entry with `previousValue` and `newValue` |
| Dashboard API | Counts, recent activity, and risk distribution |
| JWT authentication | Stateless, BCrypt, ADMIN and ANALYST roles |
| OpenAPI / Swagger | Available at `/swagger-ui.html` when running |
| Testcontainers integration test | Full flow test against a real PostgreSQL container |
| Docker Compose | One-command startup of all three services |

---

## Tech Stack

**Backend**

- Java 21
- Spring Boot 3.4
- Spring Web, Spring Security, Spring Data JPA
- JWT (`jjwt` 0.12)
- PostgreSQL 16
- Flyway (schema migrations)
- Bean Validation (Jakarta)
- Lombok
- Spring Boot Actuator
- SpringDoc OpenAPI 2.7
- JUnit 5, Testcontainers

**Frontend**

- React 18
- TypeScript
- Vite 5
- Axios
- React Router 6
- Recharts
- Context API (auth state, JWT stored in memory – not localStorage)

**Infrastructure**

- Docker + Docker Compose
- Nginx (frontend container, API reverse proxy)
- GitHub Actions CI

---

## Architecture

```
HelvetiaGuard/
├── .github/workflows/ci.yml         # GitHub Actions CI
├── helvetiaguard/
│   ├── backend/                      # Spring Boot modular monolith
│   │   └── src/main/java/com/helvetiaguard/
│   │       ├── auth/                 # Registration & login
│   │       ├── user/                 # User entity & repository
│   │       ├── customer/             # KYC customer profiles
│   │       ├── account/              # Bank accounts
│   │       ├── transaction/          # Financial transactions
│   │       ├── risk/                 # Risk engine & assessments
│   │       │   └── rules/            # 7 individual RiskRule implementations
│   │       ├── alert/                # Alert workflow
│   │       ├── audit/                # Immutable audit log
│   │       ├── dashboard/            # Summary metrics
│   │       ├── security/             # JWT filter & UserDetailsService
│   │       ├── config/               # Security, OpenAPI, CORS
│   │       └── exception/            # Global error handling (RFC 9457 ProblemDetail)
│   ├── frontend/                     # React SPA
│   └── docker-compose.yml
└── README.md
```

**Package-by-feature**: each package owns its entity, repository, service, controller, and DTOs. Cross-package dependencies are one-directional and minimal.

---

## Domain Model

```
Customer (1) ──── (N) Account (1) ──── (N) FinancialTransaction
                                               │
                                    (1) RiskAssessment
                                               │
                                         (0..1) Alert
```

| Entity | Key fields |
|---|---|
| `User` | email, passwordHash, role (ADMIN/ANALYST) |
| `Customer` | externalReference, fullName, country, riskProfile (LOW/MEDIUM/HIGH) |
| `Account` | ibanLikeReference, currency (CHF/EUR/USD/GBP), balance, status |
| `FinancialTransaction` | type, amount, currency, destinationCountry, channel |
| `RiskAssessment` | score (0–100), level (LOW/MEDIUM/HIGH/CRITICAL), explanations |
| `Alert` | status, reason, assignedTo, audit references |
| `AuditLog` | actorEmail, action, entityType, entityId, previousValue, newValue |

---

## Risk Engine

The `RiskEngineService` executes all registered `RiskRule` implementations and sums their contributions (capped at 100).

| Rule | Score | Trigger |
|---|---|---|
| `HighAmountRiskRule` | +20 / +35 | Amount > 50k / > 200k |
| `HighRiskCountryRiskRule` | +30 | Destination in FATF high-risk list |
| `InternationalTransactionRiskRule` | +10 | Cross-border transfer (non-CH) |
| `UnusualCurrencyRiskRule` | +15 | Transaction currency ≠ account currency |
| `StructuringRiskRule` | +25 | Amount in 9,000–9,999 window (below reporting threshold) |
| `HighRiskCustomerProfileRiskRule` | +5 / +20 | Customer profile MEDIUM / HIGH |
| `NewAccountHighAmountRiskRule` | +20 | Account < 30 days old and amount ≥ 5,000 |

**Risk levels:**

| Score | Level |
|---|---|
| 0–30 | LOW |
| 31–60 | MEDIUM |
| 61–85 | HIGH |
| 86–100 | CRITICAL |

Each rule returns an `explanation` string. The `RiskAssessment.explanations` field stores all contributing explanations joined by `;`, making every score fully auditable.

---

## Alert Workflow

```
Transaction created
    │
    ▼
Risk engine runs synchronously
    │
    ▼
RiskAssessment persisted
    │
    ├── Level is LOW or MEDIUM → no alert
    │
    └── Level is HIGH or CRITICAL → Alert created (status: OPEN)
                                          │
                                  Analyst reviews
                                          │
                               ┌──────────┴──────────┐
                            IN_REVIEW             (close immediately)
                               │
                         ESCALATED ──── CLOSED / FALSE_POSITIVE
```

Every status transition is recorded in `AuditLog` with the previous and new value.

---

## Testing Strategy

**Unit tests**

- `HighAmountRiskRuleTest` — boundary values for amount thresholds
- `StructuringRiskRuleTest` — structuring window detection
- `RiskEngineServiceTest` — engine composition, alert trigger, score cap

**Integration test (Testcontainers)**

`FullFlowIntegrationTest` requires Docker. It is skipped automatically when Docker is not available and runs in full in the GitHub Actions CI pipeline. It spins up a real PostgreSQL 16 container and exercises:

1. Register user
2. Login
3. Wrong password → 401
4. Create customer
5. Create account
6. Submit high-risk transaction (CRITICAL expected)
7. Verify risk assessment created
8. Verify alert created
9. Update alert status
10. Verify audit log entries

---

## Running with Docker Compose

```bash
cd helvetiaguard
docker compose up --build
```

| Service | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Actuator health | http://localhost:8080/actuator/health |

Stop:

```bash
docker compose down
```

---

## Local Development

**Prerequisites:** Java 21, Maven (via wrapper), Node 18 or later, PostgreSQL 16

**Backend:**

```bash
cd helvetiaguard/backend
./mvnw spring-boot:run
```

Set environment variables or use the defaults in `application.yml` (expects PostgreSQL on `localhost:5432`).

**Frontend:**

```bash
cd helvetiaguard/frontend
npm install
npm run dev
```

The Vite dev server proxies `/api/*` to `http://localhost:8080`.

---

## API Documentation

Swagger UI is available at `/swagger-ui.html` when the backend is running.

Endpoints:

```
POST /api/auth/register
POST /api/auth/login

GET  /api/customers
POST /api/customers
GET  /api/customers/{id}

GET  /api/accounts
POST /api/accounts
GET  /api/accounts/{id}

GET  /api/transactions
POST /api/transactions
GET  /api/transactions/{id}

POST /api/risk/evaluate/{transactionId}
GET  /api/risk/assessments

GET  /api/alerts
GET  /api/alerts/{id}
PATCH /api/alerts/{id}/status

GET  /api/audit

GET  /api/dashboard/summary
```

All endpoints except auth, Swagger, and `/actuator/health` require `Authorization: Bearer <token>`.

---

## Roadmap

- Kafka event streaming for transaction ingestion
- Microservice extraction of the risk engine
- WebSocket real-time alert notifications
- ML-based risk score as an additional rule
- Role-based UI (admin vs analyst views)
- Pagination and filtering on list endpoints
- Prometheus metrics endpoint

---

## Author

**Bryant Giorgini**  
Software Engineer — Backend & Full-Stack  
Switzerland
