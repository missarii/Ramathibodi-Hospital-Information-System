# Architecture Design

## 1. Architectural Style
The system employs a **Microservices Architecture** organized around **Domain-Driven Design (DDD)** bounded contexts. This replaces the legacy monolithic JBoss web application.

Key Architectural Patterns utilized:
- **API-First Design**: RESTful APIs mapping to maturity levels 2-3.
- **Database-per-Service**: Strong isolation where no service can access another service's database directly.
- **Event-Driven Architecture**: Non-critical domain workflows (e.g., notifying a doctor when a critical lab result is available) are handled asynchronously via RabbitMQ events.
- **Saga Pattern Readiness**: Orchestration and eventual consistency are in place for cross-domain transactions.

## 2. Infrastructure Components

### 2.1 API Gateway
- Built on **Spring Cloud Gateway**.
- Serves as the single entry point for all frontend apps (Rama App, Web Portal).
- Responsibilities: Route definitions, global Rate Limiting, CORS, and JWT Bearer token validation (preventing unauthenticated requests from hitting internal network).

### 2.2 Service Registry (Eureka)
- **Spring Cloud Netflix Eureka**.
- Dynamically tracks the health and location of all service instances, allowing the Gateway to load-balance traffic without hardcoded IP addresses.

### 2.3 Configuration Server
- **Spring Cloud Config**.
- Centralized configuration repository for all microservices, allowing property changes without service recompilation.

## 3. Domain Microservices

| Service                  | Responsibility                                                                                     | Data Storage |
|--------------------------|----------------------------------------------------------------------------------------------------|--------------|
| **Identity Service**     | Users, Roles, Permissions, Login, JWT issuing, centralized Audit Logging (PDPA compliance).        | PostgreSQL   |
| **Patient Service**      | Core Patient aggregates, demographic info, HN generation, allergy tracking, patient merging.       | PostgreSQL   |
| **Encounter Service**    | Outpatient/Inpatient clinical encounters, EMR notes, ICD-10 diagnoses, Vital signs.                | PostgreSQL   |
| **Appointment Service**  | Doctor scheduling, calendars, clinic queue management, check-in channels.                          | PostgreSQL   |
| **Order (CPOE) Service** | Clinical orders (Med, Lab, Img). Contains parallel `CompletableFuture` Drug Interaction checkers.  | PostgreSQL   |
| **Laboratory Service**   | Specimen tracking, test results, critical value notification alerts.                               | PostgreSQL   |
| **Pharmacy Service**     | Prescription validation, dispensing workflows, and real-time drug inventory management.            | PostgreSQL   |
| **ADT Service**          | Admission, Discharge, Transfer workflows, and real-time Hospital Bed status tracking.              | PostgreSQL   |
| **Billing Service**      | Invoice generation, charge capture, insurance claims, and external payment gateway logging.        | PostgreSQL   |
| **Notification Service** | Multi-channel communication (SMS, Email, LINE, Push) to staff and patients.                        | PostgreSQL   |
| **Master Data Service**  | Centralized dictionary (ICD-10, Formulary drugs) cached via Hibernate L2 Cache for performance.    | PostgreSQL   |
| **Integration Service**  | HAPI-HL7 powered service that transforms domain models into `ADT^A01` / `ORU^R01` messages.        | PostgreSQL   |

## 4. Security & Compliance
- **Authentication**: Stateful login converting into stateless JWTs via `his-identity-service`.
- **Authorization**: `@PreAuthorize` tags on endpoints enforcing strict clinical roles (e.g., `ROLE_DOCTOR`, `ROLE_ADMIN`).
- **Auditing**: Global `audit_log` tables track every clinical modification and viewing action to ensure full PDPA and Hospital Accreditation compliance.
- **Concurrency**: Optimistic locking (`@Version`) used heavily in JPA entities to prevent race conditions during concurrent clinical updates.
