# Ramathibodi HIS – Backend Structure


## Maven Multi-Module Structure

Maven multi-module project covering all 13 microservices from the architecture document.

```
ramathibodi-his/
├── pom.xml                          (parent BOM)
├── his-common/                      (shared models, utils, exceptions)
├── his-config-server/               (Spring Cloud Config)
├── his-discovery-server/            (Eureka)
├── his-api-gateway/                 (Spring Cloud Gateway)
├── his-identity-service/            (OAuth2/JWT, RBAC)
├── his-patient-service/             (Demographics, HN)
├── his-appointment-service/         (Scheduling, Queue)
├── his-encounter-service/           (EMR, Clinical Notes)
├── his-order-service/               (CPOE)
├── his-laboratory-service/          (LIS, Results)
├── his-pharmacy-service/            (Dispensing, Inventory)
├── his-adt-service/                 (Admission/Discharge/Transfer)
├── his-billing-service/             (Charges, Payments)
├── his-notification-service/        (SMS/Email/Push)
├── his-masterdata-service/          (Drugs, ICD, Departments)
├── his-integration-service/         (HL7, External)
└── docker-compose.yml
```

## Build Order
1. his-common
2. his-config-server
3. his-discovery-server
4. his-api-gateway
5. All domain services (parallel)

## Key Technical Decisions
- Java 17, Spring Boot 2.7.x, Maven
- PostgreSQL per service
- RabbitMQ for async events
- JWT / OAuth2 security
- Flyway for DB migrations
- SpringDoc OpenAPI 3
- Resilience4j circuit breakers
- Docker Compose for local dev
