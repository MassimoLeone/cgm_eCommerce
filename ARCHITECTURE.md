# Architecture and Design Overview

## Goals
A clean, extensible Spring Boot backend for a simplified e-commerce backend with:
- Products, Customers, Orders
- Stock validation and stock deduction on order create
- "Frequently Bought Together" (FBT) suggestions
- Clear REST API, testing, and easy local run

This aligns with the assignment’s deliverables for design, REST, persistence, testing, and optional multi-tenancy.
Because this is a basic, functional version of required application it will be further called Minimum Viable Product (MVP).

## Tech Stack
- **Java 21**
- **Spring Boot 3.5.5**
- **PostgreSQL 15**, **Flyway** migrations
- **Spring Data JPA**, **Bean Validation**, **Actuator**
- **Basic Auth** (ADMIN/READER) for MVP
- **springdoc-openapi** for Swagger UI
- **Testcontainers** + JUnit for integration tests
- **JaCoCo** test coverage

## Architecture
Layered, package-by-feature:
- **api**: Controllers, DTOs, error handling (`ProblemDetail`).
- **service**: Interfaces (`..Service`) and `impl` implementations for business logic; `OrderService` enforces stock rules + optimistic locking; 
  `FbtService` performs FBT queries and returns human-readable suggestions (sku/name/frequency).
- **repo**: Spring Data repositories, JPQL projections, `@EntityGraph` for read models.
- **domain**: JPA entities (`Product`, `Customer`, `Order`, `OrderItem`), UUID keys, money/currency as `DECIMAL(19,4)`.
- **config**: security, OpenAPI, request correlation (`MDC`) filter, typed `AppProperties`.
- **bootstrap for demo profile**: deterministic seeding and a protected reset endpoint for reviewers.

**Key tradeoffs**
- **PostgreSQL** chosen for SQL features (CTEs, indexing flexibility) and great tooling.
- **Basic Auth** kept minimal to avoid auth complexity in MVP, but replaceable later.
- **Idempotency** (robust against undesired retries) implemented at the endpoint level with a small JDBC layer for safety on retries.
- **FBT** done with SQL-query over orders; scope flag (tenant/global/hybrid) is given to extend FBT-computation between several tenants.

## Data Model (core)
Tables: `products`, `customers`, `orders`, `order_items`, `idempotency_keys`.  
Important constraints: unique sku/email (active), FK from items→orders/products, `ON DELETE CASCADE` on `order_items`. Flyway creates and evolves schema; migrations are forward-only.

## Algorithms / Business Rules
- **Order create**: validate stock for all items → deduct with optimistic locking retry → persist order + items → compute total. Ensures atomicity and prevents overselling.
- **FBT**: for product *P*, count co-occurring items across the same orders; return top-N by frequency with a deterministic tie-break; include sku/name for readability.
- **Idempotency**: `Idempotency-Key` + hash(request) stored in `idempotency_keys`. Replays prior result on retry; 409 on key collision with a different request.

## Testing
- **Integration tests** with **Testcontainers Postgres** to exercise real SQL, Flyway, and Spring wiring:
    - Order service rules (stock deduction, insufficient stock)
    - FBT correctness (top-N ordering)
    - Idempotency behavior (201 for replay, 409 for collision)
    - Security smoke tests (roles)
- Coverage reported via **JaCoCo**.

## Extensibility
- Multi-tenancy: designed to add `tenant_id` discriminator + tenant header resolver; FBT already prepared to branch by scope when the column is added.
- Replace Basic Auth with OAuth/OIDC; add caching; async outbox for events; pagination (left out intentionally for time).

