# Ramathibodi Hospital Information System (HIS) – Modern Backend

Welcome to the **Ramathibodi Hospital Information System** modern backend project. This repository contains the complete microservices-based backend restructuring of the Faculty of Medicine Ramathibodi Hospital, Mahidol University.

## Project Overview

This project transforms the legacy web-based Java system into a clean, modern, scalable, and highly available microservices architecture. It strictly adheres to the approved technical design (Version 1.0, August 2022) to ensure it retains 100% of existing functional features while fully utilizing **Core Java 17, Spring Boot, Hibernate/JPA, and microservices concepts**.

The architecture ensures high availability, security, maintainability, and future extensibility while preserving clinical workflows and regulatory compliance (PDPA, hospital accreditation requirements).

## Features Implemented
The backend covers the following 12 domain and infrastructure services representing the core functionalities of the hospital:
- **Patient Management**: Registration, demographics, HN generation, merging.
- **Appointment & Scheduling**: Online/counter booking, doctor queues, checking in.
- **Clinical Documentation (EMR)**: Outpatient/Inpatient notes, vital signs, discharge summaries.
- **Computerized Physician Order Entry (CPOE)**: Drug/Lab/Imaging orders with parallel drug-interaction checks.
- **Laboratory Information System (LIS)**: Sample tracking and critical value results.
- **Pharmacy Management**: Prescription dispensing workflows and inventory levels.
- **Admission-Discharge-Transfer (ADT)**: Bed allocation, transfers, and real-time ward status.
- **Billing & Revenue Cycle**: Invoice tracking, itemized charges, and payment gateway integration.
- **Master Data**: Centralized ICD-10 and Drug formularies.
- **Interoperability**: HL7 v2.5 integration with capabilities for ADT and Lab Result reporting.
- **Notifications**: Email, SMS, LINE, and Push integrations.
- **Security & Access (IAM)**: OAuth2 / JWT-based authentication, RBAC authorization, and comprehensive clinical auditing.

## How to Run

### Prerequisites
- **Java 17** (or up to Java 21)
- **Maven 3.8+**
- **Docker & Docker Compose**

### 1. Start Infrastructure
Run the following command from the root `ramathibodi-his/` directory to spin up the local development databases, RabbitMQ, and Redis:
```bash
docker-compose up -d
```
*This starts 12 PostgreSQL instances, 1 RabbitMQ instance, and 1 Redis instance.*

### 2. Build the Project
```bash
mvn clean install -DskipTests
```

### 3. Start the Application
Run the services in the following order:
1. `his-config-server` (Port 8888)
2. `his-discovery-server` (Port 8761)
3. `his-api-gateway` (Port 8080)
4. Domain Services (`his-identity-service`, `his-patient-service`, etc.)

Once running, the API Gateway at `http://localhost:8080` will automatically route traffic and provide aggregated OpenAPI documentation.
