# jpa-lab

A progressive, hands-on **Spring Data JPA & Hibernate** engineering lab backed by **Dockerized PostgreSQL**, built incrementally to verify ORM behavior, generated SQL logs, transactional boundaries, and query performance at every layer.

Instead of treating persistence as a black box, each milestone in this repository isolates a core JPA concept, verifies the exact Hibernate SQL output, and enforces clean Entity–DTO boundaries.

## Current Architecture (Completed through Step 2)

```text
HTTP Client (JSON)
       │
       ▼
┌─────────────────────┐
│  AccountController  │  REST routing, payload validation & HTTP status semantics
└──────────┬──────────┘
           │ DTOs (CreateAccountRequest, UpdateAccountRequest, AccountResponse)
           ▼
┌─────────────────────┐
│   AccountService    │  Business rules, normalization & Entity <-> DTO mapping
└──────────┬──────────┘
           │ JPA Entity (AccountEntity)
           ▼
┌─────────────────────┐
│  AccountRepository  │  Spring Data JpaRepository<AccountEntity, Long>
└──────────┬──────────┘
           │ Hibernate ORM / JDBC (SQL logging enabled)
           ▼
┌─────────────────────┐
│ PostgreSQL (Docker) │  Relational persistence (accounts table)
└─────────────────────┘
```

## Engineering & Persistence Highlights
-  **Relational Entity Mapping (`AccountEntity`):** Maps to the `accounts` table with explicit column constraints (`nullable = false`, `unique = true` on `email`, `updatable = false` on `created_at`) and `GenerationType.IDENTITY` primary keys.

- **Monetary Precision Modeling:** Stores balances in integer paise (`balance_paise`) in PostgreSQL while exposing clean rupee contracts (`initialDepositRupees`, `balanceRupees`) via Java `record` DTOs.

- **Strict Entity–DTO Separation:** Keeps JPA persistence state isolated from REST contracts to prevent internal field leakage and future lazy-loading serialization pitfalls.

- **Hibernate SQL Observability:** Configured with `spring.jpa.show-sql=true` and `hibernate.format_sql=true` to inspect `INSERT`, `SELECT`, `UPDATE` (dirty checking), and `DELETE` lifecycle queries directly in logs.

## Tech Stack
- **Language:** Java 21

- **Framework:** Spring Boot (Spring Web, Spring Data JPA / Hibernate)

- **Database:** PostgreSQL 16 (Docker)

- **Build Tool:** Maven (./mvnw)

## Project Structure
```text
jpa-step-lab/
├── LICENSE
├── README.md
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── swapnil/
    │   │           └── jpalab/
    │   │               ├── JpaStepLabApplication.java
    │   │               ├── controller/
    │   │               │   └── AccountController.java
    │   │               ├── dto/
    │   │               │   ├── AccountResponse.java
    │   │               │   ├── CreateAccountRequest.java
    │   │               │   └── UpdateAccountRequest.java
    │   │               ├── model/
    │   │               │   └── AccountEntity.java
    │   │               ├── repository/
    │   │               │   └── AccountRepository.java
    │   │               └── service/
    │   │                   └── AccountService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/
            └── com/
                └── swapnil/
                    └── jpalab/
                        └── JpaStepLabApplicationTests.java
```

## Getting Started
### 1. Start PostgreSQL via Docker

```bash
docker run -d \
  --name jpa-lab-postgres \
  -e POSTGRES_DB=jpalab \
  -e POSTGRES_USER=jpalab_user \
  -e POSTGRES_PASSWORD=jpalab_pass \
  -p 5432:5432 \
  -v jpalab_pgdata:/var/lib/postgresql/data \
  postgres:18
```

### 2. Run the Spring Boot Application
```bash
./mvnw spring-boot:run
```

## API Endpoints (/api/accounts)
| Method | Endpoint | Description | Request Body | Response Codes |
|--------|----------|-------------|--------------|----------------|
| `POST` | `/api/accounts` | Create a new bank account | `CreateAccountRequest` | `201 Created` (`Location` header) / `400 Bad Request` |
| `GET` | `/api/accounts` | Retrieve all accounts | — | `200 OK` |
| `GET` | `/api/accounts/{id}` | Retrieve account by ID | — | `200 OK` / `404 Not Found` |
| `PUT` | `/api/accounts/{id}` | Update account details & balance | `UpdateAccountRequest` | `200 OK` / `400 Bad Request` / `404 Not Found` |
| `DELETE` | `/api/accounts/{id}` | Delete an account by ID | — | `204 No Content` / `404 Not Found` |

## Sample curl Verification
```bash
# Create an account
curl -i -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"holderName":"John Doe","email":"john@example.com","initialDepositRupees":1500}'

# Fetch all accounts
curl -i http://localhost:8080/api/accounts

# Fetch account by ID
curl -i http://localhost:8080/api/accounts/1

# Update account (triggers Hibernate dirty-checking UPDATE)
curl -i -X PUT http://localhost:8080/api/accounts/1 \
  -H "Content-Type: application/json" \
  -d '{"holderName":"John Doe","email":"john.dev@example.com","balanceRupees":2500,"active":true}'

# Delete account
curl -i -X DELETE http://localhost:8080/api/accounts/1
```

## Progressive Lab Roadmap
[x] Step 1 — Setup & `@Entity` Mapping: Configured Dockerized PostgreSQL, Hibernate SQL logging, `AccountEntity` schema constraints, and DTO boundaries.

[x] Step 2 — `JpaRepository` & Full CRUD: Built `AccountService` and REST CRUD endpoints; verified `INSERT`, dirty-checking `UPDATE`, and `DELETE` SQL execution flows.

[ ] Step 3 — Derived Query Methods: Query creation from method signatures (`findByEmailIgnoreCase`, `existsByEmail`, status & balance filters).

[ ] Step 4 — Custom `@Query` (JPQL & Native SQL): Parameterized JPQL queries, native PostgreSQL reporting queries, and lightweight projections.

[ ] Step 5 — Entity Relationships (`@OneToMany` & `@ManyToOne`): Modeling `TransactionEntity` ledger entries with `FetchType.LAZY` and bidirectional consistency helpers.

[ ] Step 6 — `@Transactional` & Rollback Semantics: Atomic multi-step ledger transfers, `readOnly = true` optimizations, and unchecked exception rollback verification.

[ ] Step 7 — Lazy Loading & N+1 Query Optimization: Reproducing `1 + N` query bottlenecks in logs and resolving them with `JOIN FETCH`, `@EntityGraph`, and batch fetching.

## License
This project is licensed under the [MIT License](LICENSE).