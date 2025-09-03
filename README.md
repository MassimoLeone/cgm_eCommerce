
# Getting Started

## What this is
A clean Spring Boot backend application for products, customers, orders, and "Frequently Bought Together"”" recommendations, with stock rules, 
idempotent order creation, Swagger docs, and integration tests.

This implements the assignment requirements (design doc, REST API, relational DB, tests).

See also [ARCHITECTURE.md](ARCHITECTURE.md)

## Run locally with Dockerized Postgres
```bash
docker compose up -d
./mvnw clean spring-boot:run

### or demo data (recommended)
 Run with the demo profile to auto-seed products, customer, and 6 orders:
`SPRING_PROFILES_ACTIVE=demo ./mvnw spring-boot:run`

To reset the demo DB and re-seed (or by using provided Postman-collection):
`curl -u admin:admin123 -X POST "http://localhost:8080/api/demo/reset?reseed=true" \
-H "X-Demo-Reset-Confirm: YES"`

## Prerequisites
- Java 21
- Maven 3.9+
- Docker Desktop (for local Postgres via Docker Compose **or** for Testcontainers in tests)

## Run locally (with demo data)
```bash
# Start Postgres in Docker (first terminal)
docker compose up -d

# Start app with demo profile (second terminal)
SPRING_PROFILES_ACTIVE=demo ./mvnw spring-boot:run
# Swagger-UI: http://localhost:8080/swagger-ui/index.html
# Basic Auth:
#  - admin/nimda (read/write)
#  - reader/reader123 (read-only)
