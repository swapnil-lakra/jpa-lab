# jpa-lab

A progressive, hands-on **Spring Data JPA & Hibernate** engineering lab backed by **Dockerized PostgreSQL**, built incrementally to verify ORM behavior, generated SQL logs, transactional boundaries, and query performance at every layer.

Instead of treating persistence as a black box, each milestone in this repository isolates a core JPA concept, verifies the exact Hibernate SQL output, and enforces clean Entity–DTO boundaries.

## Current Architecture (Completed through Step 7 + Validation & Configuration Profiles)

```text
HTTP Client (JSON)
       │
       ▼
┌─────────────────────┐
│  AccountController  │  REST routing, query params, payload checks & HTTP status codes
└──────────┬──────────┘
           │ DTOs (CreateAccountRequest, UpdateAccountRequest, AccountResponse)
           ▼
┌─────────────────────┐
│   AccountService    │  Business rules, duplicate email guard, normalization & DTO mapping
└──────────┬──────────┘
           │ Derived Query Methods + JPQL & Native @Query + JpaRepository
           ▼
┌─────────────────────┐
│  AccountRepository  │  Query derivation, named-param JPQL, native SQL & fail-fast check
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

- **Derived Query Methods & Fail-Fast Validation:** Built query methods (`findByEmailIgnoreCase`, `existsByEmailIgnoreCase`, `findByActiveTrueAndBalancePaiseGreaterThanEqualOrderByBalancePaiseDesc`, `findByHolderNameContainingIgnoreCase`) mapped against `AccountEntity` Java fields, and verified Spring Data JPA's fail-fast startup validation (`PropertyReferenceException`) when a method name contains a field typo.

- **Custom JPQL & Native PostgreSQL `@Query` :** Implemented named-parameter JPQL (`searchAccounts`) supporting optional nullable filters (`:active`, `:minBalancePaise`) and native PostgreSQL aggregation (`sumBalancePaiseByActiveNative`) using `COALESCE(SUM(balance_paise), 0)` to safely handle empty result sets.

- **Hibernate SQL Observability:** Configured with `spring.jpa.show-sql=true` and `hibernate.format_sql=true` to inspect `INSERT`, `SELECT`, ( `WHERE`, `ORDER BY`, `UPPER(...) LIKE ...`, `COALESCE(SUM(...))`), dirty-checking `UPDATE`, and `DELETE` queries directly in logs.

- **Bidirectional Relational Modeling (`@OneToMany` & `@ManyToOne`):** Modeled `TransactionEntity` (`@ManyToOne(fetch = FetchType.LAZY)`, `account_id` foreign key, `TransactionType` enum) linked to `AccountEntity` (`@OneToMany(mappedBy = "account", fetch = FetchType.LAZY)`) with `addTransaction`/`removeTransaction` consistency helpers and verified that `GET /api/accounts/{id}` does not trigger `transactions` SQL queries unless the collection is accessed.

- **Transactional Boundaries, Dirty Checking & Rollback Safety (`@Transactional`):** Wrapped multi-step fund transfers (`transferFund`) in `@Transactional` to enforce atomic balance updates (`sender` and `receiver`) alongside `DEBIT`/`CREDIT` ledger entry creation with automatic rollback on unchecked exceptions (`IllegalArgumentException` / `IllegalStateException`), relied on Hibernate persistence-context dirty checking for managed entity updates, and applied `@Transactional(readOnly = true)` on read queries.

- **N+1 Query Diagnosis & `LEFT JOIN FETCH` Optimization:** Reproduced `1 + N` SQL query patterns when loading accounts and accessing lazy `transactions` collections under `@Transactional(readOnly = true)`, and eliminated extra round-trips using a `DISTINCT LEFT JOIN FETCH` query (`findAllWithTransactions`) while preserving zero-transaction accounts and inspecting query execution in logs.

- **Request Validation & Centralized Exception Handling (`@Valid`, `@NotNull`, `@RestControllerAdvice`):** Enforced Jakarta Bean Validation constraints (`@NotNull`, `@NotBlank`, `@Positive`, `@Email`) on incoming request DTOs via `@Valid` in `AccountController`, and centralized validation (`MethodArgumentNotValidException`), malformed JSON (`HttpMessageNotReadableException`), domain/business errors (`IllegalArgumentException` / `IllegalStateException`), and database integrity conflicts (`DataIntegrityViolationException`) inside `GlobalExceptionHandler` using a consistent `ApiErrorResponse` contract.

- **Externalized YAML Configuration & Environment Profiles (`application.yml`, `dev` / `prod`):** Migrated configuration to multi-document `application.yml` with `dev` and `prod` profiles, environment-variable placeholders (`SPRING_PROFILES_ACTIVE`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT`), `open-in-view: false`, verbose SQL logging in `dev`, and fail-fast `ddl-auto: validate` with quiet logging in `prod`.

## Tech Stack
- **Language:** Java 21

- **Framework:** Spring Boot (Spring Web, Spring Data JPA / Hibernate)

- **Database:** PostgreSQL 18 (Docker)

- **Build Tool:** Maven (`./mvnw`)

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
    │   │               │   ├── AccountTransactionsSummaryResponse.java
    │   │               │   ├── CreateAccountRequest.java
    │   │               │   ├── CreateTransactionRequest.java
    │   │               │   ├── TransactionResponse.java
    │   │               │   ├── TransferRequest.java
    │   │               │   ├── TransferResponse.java
    │   │               │   └── UpdateAccountRequest.java
    │   │               ├── exception/
    │   │               │   ├── ApiErrorResponse.java
    │   │               │   └── GlobalExceptionHandler.java
    │   │               ├── model/
    │   │               │   ├── AccountEntity.java
    │   │               │   ├── TransactionEntity.java
    │   │               │   └── TransactionType.java
    │   │               ├── repository/
    │   │               │   ├── AccountRepository.java
    │   │               │   └── TransactionRepository.java
    │   │               └── service/
    │   │                   └── AccountService.java
    │   └── resources/
    │       ├── application.properties
    │       └── application.yml
    │         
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
# Run with default (dev) profile — verbose SQL logging enabled
./mvnw spring-boot:run

# Run with prod profile and explicit environment variables
SPRING_PROFILES_ACTIVE=prod \
DB_HOST=localhost \
DB_PORT=5432 \
DB_NAME=jpalab \
DB_USERNAME=jpalab_user \
DB_PASSWORD=jpalab_pass \
SERVER_PORT=8080 \
./mvnw spring-boot:run
```

## API Endpoints (/api/accounts)
| Method | Endpoint | Description | Request Body | Response Codes |
|--------|----------|-------------|--------------|----------------|
| `POST` | `/api/accounts` | Create a new bank account | `CreateAccountRequest` | `201 Created` (`Location` header) / `400 Bad Request` |
| `POST` | `/api/accounts/{id}/transactions` | Record a `CREDIT` or `DEBIT` transaction and update balance | `CreateTransactionRequest` | `201 Created` / `400 Bad Request` / `404 Not Found` |
| `POST` | `/api/accounts/transfer` | Atomically transfer funds between two active accounts and log ledger entries | `TransferRequest` | `200 OK` / `400 Bad Request` |
| `GET` | `/api/accounts` | Retrieve all accounts | — | `200 OK` |
| `GET` | `/api/accounts/{id}` | Retrieve account by ID | — | `200 OK` / `404 Not Found` |
| `GET` | `/api/accounts/{id}/transactions` | List transactions for an account ordered by `createdAt` desc | — | `200 OK` / `404 Not Found` |
| `GET` | `/api/accounts/with-transactions/n-plus-one` | Fetch accounts and lazy transactions via standard queries to observe `1 + N` SQL logs | — | `200 OK` |
| `GET` | `/api/accounts/with-transactions/join-fetch` | Fetch accounts and transactions in a single `LEFT JOIN FETCH` query | — | `200 OK` |
| `GET` | `/api/accounts/by-email` | Case-insensitive lookup by email (`findByEmailIgnoreCase`) | `?email=...` | `200 OK` / `400 Bad Request` / `404 Not Found` |
| `GET` | `/api/accounts/high-balance` | Active accounts with balance `>= minRupees`, sorted descending | `?minRupees=1000`  | `200 OK`  |
| `GET` | `/api/accounts/search`  | Case-insensitive holder name substring search | `?name=...` | `200 OK` / `400 Bad Request` |
| `GET` | `/api/accounts/filter` | Dynamic filter via JPQL (`searchAccounts`) with optional criteria | `?active=...&minRupees=...` | `200 OK` |
| `GET` | `/api/accounts/summary/total-balance` | Total balance in rupees by active status via native SQL `SUM` + `COALESCE` | `?active=true` | `200 OK` |
| `PUT` | `/api/accounts/{id}` | Update account details & balance | `UpdateAccountRequest` | `200 OK` / `400 Bad Request` / `404 Not Found` |
| `DELETE` | `/api/accounts/{id}` | Delete an account by ID | — | `204 No Content` / `404 Not Found` |

## Sample curl Verification
```bash
# Create an account
curl -i -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"holderName":"John Doe","email":"john@example.com","initialDepositRupees":1500}'

# Case-insensitive email lookup
curl -i "http://localhost:8080/api/accounts/by-email?email=JOHN@EXAMPLE.COM"

# Active accounts with balance >= 1000 rupees, sorted by balance DESC
curl -i "http://localhost:8080/api/accounts/high-balance?minRupees=1000"

# Case-insensitive holder name search
curl -i "http://localhost:8080/api/accounts/search?name=john"

# Optional JPQL filter (with or without query parameters)
curl -i "http://localhost:8080/api/accounts/filter?active=true&minRupees=500"
curl -i "http://localhost:8080/api/accounts/filter"

# Native SQL balance aggregation by account status
curl -i "http://localhost:8080/api/accounts/summary/total-balance?active=true"

# Duplicate email check (400 Bad Request)
curl -i -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"holderName":"John Doe","email":"john@example.com","initialDepositRupees":500}'

# Fetch all accounts
curl -i http://localhost:8080/api/accounts

# Fetch account by ID
curl -i http://localhost:8080/api/accounts/1

# Record CREDIT and DEBIT transactions for account 1
curl -i -X POST http://localhost:8080/api/accounts/1/transactions \
  -H "Content-Type: application/json" \
  -d '{"type":"CREDIT","amountRupees":500,"description":"Salary credit"}'

curl -i -X POST http://localhost:8080/api/accounts/1/transactions \
  -H "Content-Type: application/json" \
  -d '{"type":"DEBIT","amountRupees":200,"description":"Grocery spend"}'

# Atomic transfer between accounts
curl -i -X POST http://localhost:8080/api/accounts/transfer \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId":3,"toAccountId":2,"amountRupees":300,"description":"Peer transfer"}'

# Rollback verification: transfer exceeding sender balance (should fail & roll back)
curl -i -X POST http://localhost:8080/api/accounts/transfer \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId":3,"toAccountId":2,"amountRupees":999999999,"description":"Should rollback"}'

# Fetch account transactions
curl -i http://localhost:8080/api/accounts/1/transactions

# Compare N+1 query pattern vs single LEFT JOIN FETCH query in SQL logs
curl -i http://localhost:8080/api/accounts/with-transactions/n-plus-one
curl -i http://localhost:8080/api/accounts/with-transactions/join-fetch

# Trigger bean validation errors (400 Bad Request with field-level validationErrors)
curl -i -X POST http://localhost:8080/api/accounts/transfer \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId":null,"toAccountId":2,"amountRupees":-50,"description":""}'

# Trigger malformed JSON handling (400 Bad Request via ApiErrorResponse)
curl -i -X POST http://localhost:8080/api/accounts/transfer \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId": 2, "toAccountId": 3'

# Update account (triggers Hibernate dirty-checking UPDATE)
curl -i -X PUT http://localhost:8080/api/accounts/1 \
  -H "Content-Type: application/json" \
  -d '{"holderName":"John Doe","email":"john.dev@example.com","balanceRupees":2500,"active":true}'

# Delete account
curl -i -X DELETE http://localhost:8080/api/accounts/1
```

## Progressive Lab Roadmap
- [x] **Step 1 — Setup &** `@Entity` **Mapping:** Configured Dockerized PostgreSQL, Hibernate SQL logging, `AccountEntity` schema constraints, and DTO boundaries.

- [x] **Step 2 —** `JpaRepository` **& Full CRUD:** Built `AccountService` and REST CRUD endpoints; verified `INSERT`, dirty-checking `UPDATE`, and `DELETE` SQL execution flows.

- [x] **Step 3 — Derived Query Methods:** Implemented `findByEmailIgnoreCase`, `existsByEmailIgnoreCase`, `findByActiveTrueAndBalancePaiseGreaterThanEqualOrderByBalancePaiseDesc`, and `findByHolderNameContainingIgnoreCase`; verified generated SQL and fail-fast startup validation on invalid property names.

- [x] **Step 4 — Custom** `@Query` **(JPQL & Native SQL):** Implemented named-parameter JPQL filtering (`searchAccounts`) and native PostgreSQL balance aggregation (`sumBalancePaiseByActiveNative` with `COALESCE`), exposed via `/filter` and `/summary/total-balance` endpoints.

- [x] **Step 5 — Entity Relationships (**`@OneToMany` **&** `@ManyToOne`**):** Modeled `TransactionEntity` ledger entries with `FetchType.LAZY`, `account_id` foreign key mapping, bidirectional sync helpers, and `/api/accounts/{id}/transactions` endpoints.

- [x] **Step 6 —** `@Transactional` **& Rollback Semantics:** Implemented atomic fund transfers with `@Transactional`, dirty-checking persistence, bidirectional association guards, `readOnly = true` read queries, and rollback verification.

- [x] **Step 7 — Lazy Loading & N+1 Query Optimization:** Reproduced `1 + N` query bottlenecks in logs and optimized loading with `DISTINCT LEFT JOIN FETCH` and read-only transactional boundaries.

- [x] **Validation & Global Exception Handling (`@Valid`, `@NotNull`, `@ControllerAdvice`, `@ExceptionHandler`):** Added `spring-boot-starter-validation`, DTO constraints, `@Valid` controller enforcement, and `@RestControllerAdvice` (`GlobalExceptionHandler` + `ApiErrorResponse`) for consistent HTTP error responses.

- [x] **Configuration (`application.yml`, `dev` / `prod` Profiles & Environment Variables):** Structured multi-profile YAML configuration with environment-variable bindings, disabled `open-in-view`, `dev` SQL observability, and strict `prod` defaults (`ddl-auto: validate`).

## License
This project is licensed under the [MIT License](LICENSE).