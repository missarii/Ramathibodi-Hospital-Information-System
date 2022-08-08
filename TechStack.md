# Technology Stack

The Ramathibodi HIS system is built on a highly resilient, scalable, and modern technology stack following industry best practices for Java enterprise systems.

## Core Language & Frameworks
- **Java 17**: Records, Streams, CompletableFuture (used extensively for async tasks like drug interaction checking), Optional, and pattern matching.
- **Spring Boot 2.7.x**: Core application framework, providing auto-configuration and production-ready endpoints (Actuator).
- **Spring Cloud 2021.0.x**: Used for microservice patterns (Eureka, Config Server, Gateway, Stream).
- **Java EE / Jakarta EE**: Validation constraints (`@Valid`, custom validators like Thai National ID), transactional boundaries (`@Transactional`), and dependency injection.

## Persistence & Data
- **PostgreSQL 15**: Primary relational database. Each microservice has its own isolated database instance (Database-per-service pattern).
- **Hibernate 5.6 & Spring Data JPA**: ORM, optimistic locking (`@Version`), soft-deletes, JPA auditing, and secondary caching for master data.
- **Flyway**: Database migration tool used automatically on service startup.

## Architecture & Integration
- **Microservices**: Domain-Driven Design (DDD) with clear bounded contexts separating clinical domains (Patient, Encounter, ADT, etc.).
- **RabbitMQ**: Message broker used for asynchronous Domain Events (via Spring Cloud Stream) to maintain eventual consistency without tight coupling.
- **HAPI HL7 (v2.3)**: Standard integration library for processing and transmitting HL7 v2.5 messages (`ADT^A01`, `ORU^R01`).

## Security
- **Spring Security & OAuth2**: Centralized authorization.
- **JWT (JSON Web Tokens)**: Cryptographically signed tokens containing user claims, roles, and permissions passed across the API Gateway.
- **RBAC**: Fine-grained role-based access control protecting clinical records.

## Quality, API & Observability
- **SpringDoc OpenAPI 3**: Contract-first REST API definitions dynamically generated for all services and aggregated at the Gateway.
- **Resilience4j**: Handles circuit breaking, rate limiting, and fault tolerance at the gateway layer.
- **MapStruct**: Type-safe and performant object mapping between Entities and DTOs.
- **Lombok**: Boilerplate reduction.
- **Docker Compose**: Container orchestration for the local development environment.
