# Secure Ledger

Secure Ledger lets signed-in users record transactions and review their
own history.

## Table of Contents

- [Screenshots](#screenshots)
- [1. Project Overview](#1-project-overview)
- [2. Key Features](#2-key-features)
- [3. Technology Stack](#3-technology-stack)
- [4. System Architecture](#4-system-architecture)
- [5. Project Structure](#5-project-structure)
- [6. Database Design](#6-database-design)
- [7. Security](#7-security)
- [8. Getting Started](#8-getting-started)
- [9. Environment Configuration](#9-environment-configuration)
- [10. API Documentation](#10-api-documentation)
- [11. API Testing](#11-api-testing)
- [12. Technical Decisions and Trade-offs](#12-technical-decisions-and-trade-offs)
- [13. Known Limitations](#13-known-limitations)
- [14. Future Improvements](#14-future-improvements)
- [Author](#author)

## Screenshots

### Desktop

Transaction history with date filters, sorting by amount, and pagination.

![Desktop transaction history with date filters and pagination](docs/screenshots/transactions-desktop.jpg)

### Mobile

Transaction history with collapsed filters and one transaction expanded.

![Mobile transaction history with one transaction expanded](docs/screenshots/transactions-mobile.jpg)

## 1. Project Overview

The application combines a Spring Boot REST API, a PostgreSQL database,
and a Vue 3 frontend, with Docker Compose providing a reproducible
environment for development and evaluation.

### Project Objectives

- Secure authentication and authorization.
- Financial transaction integrity.
- User-level data isolation.
- Input validation and defensive programming.
- Efficient transaction retrieval.
- Responsive and accessible user interface.
- Reproducible development and deployment environments.

## 2. Key Features

### Authentication

- User registration and login.
- JWT-based stateless authentication.
- BCrypt password hashing.
- Protected frontend routes.
- Automatic session expiration.
- Generic error responses for invalid credentials.

### Transaction Management

- Create and retrieve financial transactions.
- User-specific transaction history.
- Server-side pagination.
- Sorting by creation date and amount.
- Date range filtering.
- Currency and IBAN validation.
- Positive monetary amount validation.
- Automatic transaction history updates after successful creation.

### User Experience

- Responsive layouts for desktop, tablet, and mobile devices.
- Reusable form and interface components.
- Inline form validation.
- Loading, empty, success, and error states.
- Accessible form controls and feedback messages.
- Transaction creation through a modal dialog.

## 3. Technology Stack

### Backend

| Technology               | Purpose                                      |
| ------------------------ | -------------------------------------------- |
| Java 21 LTS              | Application programming language             |
| Spring Boot 4            | REST API and application framework           |
| Spring Security          | Authentication and authorization             |
| Spring Data JPA          | Persistence abstraction                      |
| Hibernate                | Object-relational mapping                    |
| PostgreSQL 16            | Relational database                          |
| Flyway                   | Database schema migrations                   |
| Jakarta Bean Validation  | Request validation                           |
| Apache Commons Validator | IBAN validation                              |
| Maven Wrapper            | Dependency management and application builds |
| Springdoc OpenAPI        | API contract documentation                   |

### Frontend

| Technology         | Purpose                                  |
| ------------------ | ---------------------------------------- |
| Vue 3              | Component-based user interface           |
| TypeScript         | Static typing                            |
| Vite               | Development server and production builds |
| Tailwind CSS 4     | Responsive styling                       |
| Pinia              | Authentication state management          |
| TanStack Vue Query | Server state and cache management        |
| Vue Router         | Navigation and route protection          |
| Axios              | HTTP communication                       |

### Infrastructure and Development

| Technology         | Purpose                               |
| ------------------ | ------------------------------------- |
| Docker             | Application containerization          |
| Docker Compose     | Multi-container orchestration         |
| Nginx              | Static file serving and reverse proxy |
| Git                | Version control                       |
| GitHub             | Source code repository                |
| Postman Collection | API evaluation                        |
| Newman             | Command-line API collection execution |

## 4. System Architecture

Secure Ledger follows a layered backend architecture and a component-based
frontend architecture.

The frontend communicates with the backend through a REST API.
The backend is responsible for authentication, authorization, business
validation, and persistence.

### Architecture Diagram

```mermaid
flowchart TD
    Browser["Web Browser"]

    subgraph Frontend["Frontend Container"]
        Nginx["Nginx"]
        Vue["Vue 3 Application"]
    end

    subgraph Backend["Backend Container"]
        Security["Spring Security / JWT"]
        Controllers["REST Controllers"]
        Services["Service Layer"]
        Repositories["Spring Data JPA / Hibernate"]
    end

    subgraph Database["Database Container"]
        PostgreSQL[("PostgreSQL")]
    end

    Browser -->|HTTP :3000| Nginx
    Nginx -->|Static assets| Vue
    Nginx -->|Reverse proxy /api/v1| Security
    Security --> Controllers
    Controllers --> Services
    Services --> Repositories
    Repositories -->|JDBC| PostgreSQL
```

### Backend Responsibilities

- **Controller layer:** HTTP request handling and API contracts.
- **Service layer:** business logic, transaction boundaries, and
  authenticated user ownership.
- **Repository layer:** database access and paginated queries.
- **Security layer:** JWT generation, validation, authentication,
  and authorization.
- **DTO layer:** request validation and controlled API representations.
- **Exception handling:** consistent HTTP error responses.

### Frontend Responsibilities

- **Views:** authentication pages and transaction dashboard.
- **Components:** reusable interface elements and transaction controls.
- **Services:** centralized communication with the REST API.
- **Hooks:** transaction queries and mutations.
- **Stores:** authentication state and session lifecycle.
- **Router:** navigation and access control.
- **Utilities:** validation, JWT decoding, and API error normalization.

### Transaction Request Flow

1. The user submits a transaction through the frontend.
2. Client-side validation checks the submitted values.
3. Axios sends the request with the JWT access token.
4. Spring Security validates the token.
5. The backend validates the request body.
6. The service resolves ownership from the authenticated user identity.
7. The transaction is persisted in PostgreSQL.
8. The API returns the created transaction.
9. Vue Query invalidates the relevant transaction queries.
10. The transaction history updates without a full page reload.

## 5. Project Structure

```text
secure-ledger/
├── backend/
│   ├── .mvn/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/dev/angelaraoz/secureledger/
│   │   │   │   ├── auth/
│   │   │   │   ├── config/
│   │   │   │   ├── exception/
│   │   │   │   ├── security/
│   │   │   │   ├── transaction/
│   │   │   │   └── user/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       └── application.yaml
│   │   └── test/
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── hooks/
│   │   ├── router/
│   │   ├── services/
│   │   ├── stores/
│   │   ├── types/
│   │   ├── utils/
│   │   ├── views/
│   │   ├── App.vue
│   │   ├── main.ts
│   │   └── style.css
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── .env.example
│   ├── nginx.conf
│   ├── package.json
│   └── package-lock.json
├── .env.example
├── .gitignore
├── docker-compose.yml
├── postman_collection.json
└── README.md
```

## 6. Database Design

The application uses a relational data model consisting of users and
financial transactions.

### Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ TRANSACTIONS : owns

    USERS {
        bigint id PK
        varchar username UK
        varchar password_hash
    }

    TRANSACTIONS {
        bigint id PK
        bigint user_id FK
        numeric amount
        varchar currency
        varchar description
        varchar counterparty_iban
        timestamptz created_at
    }
```

### Users

| Column        | Type         | Purpose                |
| ------------- | ------------ | ---------------------- |
| id            | BIGINT       | Primary key            |
| username      | VARCHAR(100) | Unique user identifier |
| password_hash | VARCHAR(255) | BCrypt password hash   |

### Transactions

| Column            | Type          | Purpose                              |
| ----------------- | ------------- | ------------------------------------ |
| id                | BIGINT        | Primary key                          |
| user_id           | BIGINT        | Foreign key referencing the owner    |
| amount            | NUMERIC(19,4) | Exact monetary amount                |
| currency          | VARCHAR(3)    | ISO 4217 currency code               |
| description       | VARCHAR(500)  | Transaction description              |
| counterparty_iban | VARCHAR(34)   | Counterparty bank account identifier |
| created_at        | TIMESTAMPTZ   | Transaction creation timestamp       |

### Data Integrity

The database schema enforces:

- Primary key uniqueness.
- Unique usernames.
- Mandatory transaction ownership.
- Referential integrity through foreign keys.
- Positive monetary amounts.
- Currency and IBAN format constraints.
- Non-empty transaction descriptions.
- Required transaction timestamps.

Monetary amounts are represented using Java `BigDecimal` and PostgreSQL
`NUMERIC(19,4)` to avoid floating-point arithmetic in backend financial
data processing.

The backend additionally validates currency codes and IBAN checksums.

### Database Migrations

Flyway manages the database schema through versioned SQL migrations.

| Migration                            | Purpose                                                  |
| ------------------------------------ | -------------------------------------------------------- |
| V1\_\_create_users_table.sql         | Creates the users table                                  |
| V2\_\_create_transactions_table.sql  | Creates the transactions table and integrity constraints |
| V3\_\_create_transaction_indexes.sql | Creates transaction retrieval indexes                    |

Migrations are executed automatically when the backend starts.

Hibernate validates the database schema instead of generating or modifying
it automatically.

### Indexing Strategy

A composite B-tree index is defined on:

```sql
(user_id, created_at DESC, id DESC)
```

The index supports user-scoped transaction retrieval, date range filtering,
and the default chronological ordering.

Transaction retrieval uses server-side pagination to limit the number of
records returned by each request.

A secondary identifier-based ordering provides deterministic results when
multiple transactions have the same primary sorting value.

## 7. Security

### Authentication

The application uses stateless JWT authentication.

- Passwords are hashed using BCrypt before persistence.
- Successful registration and login return a signed JWT.
- JWTs are signed using HS256.
- The token subject contains the authenticated user's identifier.
- Token signatures, expiration, and issuer are validated by the backend.
- The default access token lifetime is one hour.
- Protected requests require a valid Bearer token.

Example authorization header:

```http
Authorization: Bearer <access-token>
```

### Authorization and User Isolation

Transaction ownership is resolved from the authenticated JWT subject.

The backend does not rely on a client-supplied user identifier when
creating or retrieving transactions.

Transaction queries are scoped to the authenticated user, preventing
access to another user's transaction history through the exposed API.

This design addresses Broken Object Level Authorization (BOLA) risks
within the implemented transaction operations.

Frontend route guards improve navigation and user experience but are
not treated as a substitute for backend authorization.

### Input Validation

Validation is applied at multiple levels:

1. Frontend validation for immediate user feedback.
2. Backend request validation for authoritative business rules.
3. Database constraints for persistent data integrity.

The application validates:

- Username and password requirements.
- BCrypt password byte-length limitations.
- Positive transaction amounts.
- Monetary precision and scale.
- Supported ISO 4217 currency codes.
- Transaction description length.
- IBAN format and checksum.
- Pagination parameters.
- Supported sorting fields and directions.
- Date range consistency.

### Session Management

Access tokens are stored in memory on the frontend.

Tokens are not persisted in `localStorage` or `sessionStorage`.

```bash
The frontend clears authentication state and cached server data when
the session expires or the user logs out.

Refreshing the browser requires authentication again.
```

### Error Handling

The API uses RFC 9457 Problem Details for consistent error responses.

Invalid authentication credentials return a generic HTTP 401 response
without distinguishing between an unknown username and an incorrect
password.

Unexpected server errors are logged internally without exposing stack
traces to API consumers.

### CORS and Network Configuration

Allowed frontend origins are explicitly configured.

The Docker environment uses an Nginx reverse proxy to provide same-origin
communication between the frontend and the REST API.

Database, backend, and frontend ports are published on the host loopback
interface for local evaluation.

## 8. Getting Started

### Prerequisites

- Git
- Docker Engine or Docker Desktop
- Docker Compose v2

A local Java, Maven, Node.js, or PostgreSQL installation is not required
when running the complete application through Docker Compose.

### Clone the Repository

```bash
git clone https://github.com/Angel-cuba/secure-ledger.git
cd secure-ledger
```

### Start the Application

From the repository root, create a local environment file:

```bash
umask 077
test -f .env || cp .env.example .env
```

Generate a database password with `openssl rand -hex 24` and a signing
key with `openssl rand -base64 32`. Put the two values in
`DB_PASSWORD` and `JWT_SECRET` in `.env`, respectively.

Start the stack:

```bash
docker compose up --build -d
```

Docker Compose will:

1. Start PostgreSQL.
2. Wait for the database health check.
3. Build and start the Spring Boot backend.
4. Apply Flyway database migrations during backend startup.
5. Build the Vue application.
6. Serve the frontend through Nginx.

The initial build may take several minutes while dependencies and
container images are downloaded.

Allow the backend to complete its startup before using the application.

### Application URLs

| Service          | Address                                |
| ---------------- | -------------------------------------- |
| Frontend         | http://localhost:3000                  |
| Backend REST API | http://localhost:8080/api/v1           |
| OpenAPI JSON     | http://localhost:8080/v3/api-docs      |
| OpenAPI YAML     | http://localhost:8080/v3/api-docs.yaml |
| PostgreSQL       | localhost:5433                         |

### First Use

1. Open http://localhost:3000.
2. Register a new user account.
3. Create a financial transaction.
4. Review the transaction history.
5. Explore pagination, sorting, and date range filtering.

No predefined user account or manual database initialization is required.

### Check Container Status

```bash
docker compose ps
```

### View Application Logs

```bash
docker compose logs -f backend
```

### Stop the Application

```bash
docker compose down
```

Transaction data is preserved in a named PostgreSQL volume.

### Reset the Local Database

```bash
docker compose down -v
```

**Warning:** This command permanently removes the project's database
volume, including registered users and recorded transactions.

Use it only when a complete local environment reset is intended.

## 9. Environment Configuration

Docker Compose uses defaults for local ports and service names. It
requires a database password and a JWT signing key in the environment
or in a local `.env` file.

### Backend and Database Variables

| Variable             | Default                                     | Purpose                                                          |
| -------------------- | ------------------------------------------- | ---------------------------------------------------------------- |
| DB_NAME              | secure_ledger                               | PostgreSQL database name                                         |
| DB_USERNAME          | ledger_user                                 | Database username                                                |
| DB_PASSWORD          | Required                                    | Database password                                                |
| DB_PORT              | 5433                                        | Host database port                                               |
| DB_URL               | See .env.example                            | JDBC URL for standalone backend execution                        |
| JWT_SECRET           | Required                                    | Base64-encoded signing secret (32 bytes or more before encoding) |
| JWT_EXPIRATION       | 3600                                        | Token lifetime in seconds                                        |
| CORS_ALLOWED_ORIGINS | http://localhost:5173,http://localhost:3000 | Allowed frontend origins                                         |

Inside Docker Compose, the backend connects to PostgreSQL using the
internal Docker network and the `postgres` service hostname.

The standalone JDBC URL is not used for the containerized database
connection.

### Frontend Configuration

| Variable          | Value   |
| ----------------- | ------- |
| VITE_API_BASE_URL | /api/v1 |

The Docker frontend uses a relative API base URL.

Nginx forwards API requests to the backend service without requiring
the browser to resolve internal Docker hostnames.

For standalone frontend development, `frontend/.env.example` contains
the direct backend API URL.

### Important Security Notice

Use different secrets in each environment and keep local `.env` files
out of version control. With an existing PostgreSQL volume, use the
database role's current password or rotate that password separately.
Use HTTPS, network restrictions, and a restricted database account in
production.

## 10. API Documentation

The API is documented using OpenAPI 3.0.

The OpenAPI specification is generated from the backend implementation
and is available in JSON and YAML formats.

### Endpoints

| Method | Endpoint              | Authentication | Description                  |
| ------ | --------------------- | -------------- | ---------------------------- |
| POST   | /api/v1/auth/register | No             | Register a user              |
| POST   | /api/v1/auth/login    | No             | Authenticate a user          |
| POST   | /api/v1/transactions  | Yes            | Create a transaction         |
| GET    | /api/v1/transactions  | Yes            | Retrieve transaction history |

### Register a User

```http
POST /api/v1/auth/register
Content-Type: application/json
```

```json
{
  "username": "ledgeruser",
  "password": "LedgerTest2026!"
}
```

Expected status: `201 Created`.

### Authenticate a User

```http
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "username": "ledgeruser",
  "password": "LedgerTest2026!"
}
```

Expected status: `200 OK`.

Example authentication response:

```json
{
  "accessToken": "<jwt-access-token>",
  "tokenType": "Bearer"
}
```

### Create a Transaction

```http
POST /api/v1/transactions
Authorization: Bearer <access-token>
Content-Type: application/json
```

```json
{
  "amount": 150.5,
  "currency": "EUR",
  "description": "Invoice payment",
  "counterpartyIban": "DE89370400440532013000"
}
```

Expected status: `201 Created`.

### Retrieve Transactions

```http
GET /api/v1/transactions?page=0&size=10&sort=createdAt,desc
Authorization: Bearer <access-token>
```

Expected status: `200 OK`.

### Query Parameters

| Parameter | Default        | Description                   |
| --------- | -------------- | ----------------------------- |
| page      | 0              | Zero-based page index         |
| size      | 10             | Page size between 1 and 50    |
| sort      | createdAt,desc | Sorting field and direction   |
| startDate | Optional       | Inclusive UTC start timestamp |
| endDate   | Optional       | Exclusive UTC end timestamp   |

Supported sorting fields:

- `createdAt`
- `amount`

Supported sorting directions:

- `asc`
- `desc`

Both date parameters must be provided when applying a date range filter.

Unsupported and duplicate query parameters are rejected.

### Date Range Example

```http
GET /api/v1/transactions?startDate=2026-11-01T00:00:00Z&endDate=2026-12-01T00:00:00Z
Authorization: Bearer <access-token>
```

Date filtering uses a half-open interval:

```text
startDate <= createdAt < endDate
```

The frontend converts the selected inclusive calendar date range into
the corresponding UTC interval.

### Paginated Response

```json
{
  "content": [
    {
      "id": 1,
      "amount": 150.5,
      "amountExact": "150.5",
      "currency": "EUR",
      "description": "Invoice payment",
      "counterpartyIban": "DE89370400440532013000",
      "createdAt": "2026-11-30T10:30:00Z"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

Transaction responses include `amountExact` as a decimal string.
Use it for display or arithmetic which must preserve all digits.
The numeric `amount` field remains available for existing clients.

### HTTP Status Codes

| Status | Meaning                                               |
| ------ | ----------------------------------------------------- |
| 200    | Successful request                                    |
| 201    | Resource successfully created                         |
| 400    | Malformed request or invalid query parameters         |
| 401    | Invalid credentials or missing/invalid authentication |
| 403    | Access denied                                         |
| 409    | Username already exists                               |
| 422    | Request validation failed                             |
| 500    | Unexpected server error                               |

### Validation Error Example

```json
{
  "title": "Validation failed",
  "status": 422,
  "detail": "One or more fields are invalid",
  "instance": "/api/v1/transactions",
  "errors": {
    "amount": "Amount must be positive"
  }
}
```

The frontend uses normalized API errors and field-specific validation
messages to provide meaningful user feedback.

## 11. API Testing

The repository includes a Postman v2.1 collection:

```text
postman_collection.json
```

The collection can be imported into Postman and executed against the
running Docker environment.

It automatically generates a test username, captures JWT access tokens,
and reuses them for authenticated requests.

### Execute with Postman

1. Start the application using Docker Compose.
2. Import `postman_collection.json`.
3. Open the Secure Ledger API collection.
4. Run all requests in their defined order.

The default API base URL is:

```text
http://127.0.0.1:8080/api/v1
```

### Execute with Newman

Alternatively, the collection can be executed from the command line.

Node.js and npm are required for this optional testing method.

```bash
npx --yes newman run postman_collection.json
```

### Collection Coverage

| Category        | Requests |
| --------------- | -------: |
| Authentication  |        2 |
| Transactions    |        6 |
| Error Scenarios |        6 |
| Total           |       14 |

The collection covers:

- User registration.
- Successful authentication.
- JWT access token retrieval.
- Transaction creation.
- Paginated transaction retrieval.
- Sorting by date.
- Sorting by amount.
- Date range filtering.
- Invalid authentication credentials.
- Duplicate username registration.
- Missing authentication.
- Invalid monetary amounts.
- Invalid IBAN values.
- Invalid date ranges.

### Verification Results

The collection was successfully executed using Newman against the
containerized application.

| Metric              | Result |
| ------------------- | -----: |
| Iterations          |      1 |
| Requests executed   |     14 |
| Assertions executed |     30 |
| Failed assertions   |      0 |

Each collection execution creates a new test user and a transaction.
These records remain in the local database.

The collection contains no preconfigured access tokens or real user
credentials.

### Additional Manual Verification

The application was also manually verified for:

- User-level transaction isolation.
- Protected API access.
- Transaction form validation.
- Transaction history updates.
- Pagination with multiple records.
- Date range filtering.
- Responsive frontend layouts.
- Session expiration and logout behavior.
- Nginx reverse proxy integration.
- Database migration execution.

## 12. Technical Decisions and Trade-offs

### Layered Backend Architecture

Controllers, services, repositories, DTOs, and security components
have separate responsibilities.

This approach keeps HTTP handling, business rules, and persistence
independent and easier to maintain.

### DTO-Based API Contracts

The API defines its request and response fields in DTOs. Database
entities stay internal.

### Database-Level Financial Integrity

Java BigDecimal and PostgreSQL NUMERIC are used for monetary storage
and backend processing.

PostgreSQL also checks that amounts are positive and that each transaction
belongs to an existing user.

### Server-Side Pagination

Transaction retrieval uses server-side pagination, sorting, and filtering
instead of loading the complete transaction history into the browser.

This limits response sizes and supports more efficient data retrieval
as transaction history grows.

### Client State and Server State Separation

Pinia manages authentication state.

TanStack Vue Query manages transaction retrieval, mutations, and
cache invalidation.

Transaction query keys are scoped to the authenticated user, and
cached data is cleared when the session ends.

### Transaction Submission and Retries

The transaction history updates after the API confirms the save.

I disabled automatic retries for transaction creation. A request can time
out after the transaction has been saved, so the UI asks the user to check
their history before trying again.

### Reproducible Container Builds

Multi-stage Docker builds separate compilation dependencies from
runtime application artifacts.

The backend runs as a non-root user.

The frontend is compiled into static production assets and served
through Nginx.

The Maven Wrapper and committed npm lock file support consistent
dependency resolution.

### Reverse Proxy

Nginx provides a single browser-facing origin for the frontend and API.

It also supports Vue Router history mode and returns HTTP 404 for
missing compiled static assets.

## 13. Known Limitations

The application intentionally focuses on secure transaction recording
and retrieval rather than implementing a complete banking platform.

Current limitations include:

- Authentication tokens are stored in memory, so refreshing the browser
  requires authentication again.
- JWT logout clears the client session but does not revoke an already
  issued token before its expiration.
- Amount sorting compares nominal monetary values without currency
  conversion.
- Transaction creation does not implement server-side idempotency keys.
- Offset-based pagination may become less efficient for very large
  transaction histories.
- The automated API collection provides functional coverage rather
  than exhaustive security, concurrency, or performance testing.
- Generic authentication errors reduce account enumeration through
  response messages but do not eliminate timing-based differences.
- Docker Compose targets local evaluation.

## 14. Future Improvements

- Keep users signed in after a page reload with an `HttpOnly` cookie and
  CSRF protection.
- Add idempotency keys so retrying a submission cannot create a duplicate
  transaction.

## Author

Angel Araoz

Software Engineer | Backend & Full-Stack Development

- Portfolio: https://angelaraoz.dev
- GitHub: https://github.com/Angel-cuba
- LinkedIn: https://www.linkedin.com/in/angel-araoz/
