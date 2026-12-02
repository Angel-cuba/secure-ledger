# Secure Ledger

Secure Ledger is a web application for recording financial transactions and
reviewing a private transaction history. Create an account, record a transaction,
and browse your history by date or amount. Filters and pagination run on the
server so the browser only loads the page it needs.

Each entry records an amount, currency, description, counterparty IBAN, and
creation time. The account that creates it owns the record. The IBAN is a
reference that identifies the counterparty within the ledger.

## Table of Contents

- [Run locally](#run-locally)
- [Screenshots](#screenshots)
- [What to try](#what-to-try)
- [Architecture](#architecture)
- [Project structure](#project-structure)
- [Database design](#database-design)
- [Security](#security)
- [API and Postman](#api-and-postman)
- [Technical decisions](#technical-decisions)
- [Known limitations and next steps](#known-limitations-and-next-steps)
- [Author](#author)

## Run locally

Use Git and Docker with Compose v2. The commands below use a POSIX shell and
OpenSSL to generate two local secrets. The containers supply Java, Maven,
Node.js, and PostgreSQL.

### Clone and configure

```bash
git clone https://github.com/Angel-cuba/secure-ledger.git
cd secure-ledger
test -f .env || cp .env.example .env
```

Open `.env` in the repository root. For a fresh install, run both commands and
paste each result into its corresponding field.

| Variable | Command | Used for |
| --- | --- | --- |
| `DB_PASSWORD` | `openssl rand -hex 24` | PostgreSQL password |
| `JWT_SECRET` | `openssl rand -base64 32` | Signing access tokens |

The other values in [`.env.example`](.env.example) already work for a local run.
Keep `.env` local. If you are reusing an existing PostgreSQL volume, keep the
database role's current password. PostgreSQL retains the password set when the
volume was initialized, or the one set through a later password change.

### Start and open the app

From the repository root, run:

```bash
docker compose up --build -d
```

Open [Secure Ledger](http://localhost:3000) and select **Create an account**.
After registering, choose **New transaction** to record your first entry. The
history refreshes after the API confirms the save.

The first build may take a few minutes. Compose waits for PostgreSQL's health
check before starting Spring Boot. If the frontend appears before registration
or login works, wait for the backend to finish starting and running its Flyway
migrations. `docker compose logs backend` shows startup progress if needed.

| Address | Used for |
| --- | --- |
| [http://localhost:3000](http://localhost:3000) | Web application |
| `http://127.0.0.1:8080/api/v1` | Direct API access from Postman |
| [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) | OpenAPI specification |

PostgreSQL uses the named volume `postgres_data`. Accounts and transactions
persist across container restarts and subsequent runs. Each new installation
starts with an empty ledger ready for registration.

### Local settings

The standard setup only requires the two secrets above. The remaining settings
are useful if you already have other services running locally or if you want
to run the frontend and backend separately.

| Setting | Default or source | When it matters |
| --- | --- | --- |
| `DB_NAME`, `DB_USERNAME` | `secure_ledger`, `ledger_user` | PostgreSQL database and role created when the volume is first initialized. |
| `DB_PORT` | `5433` | Host PostgreSQL port. Change it if that port is already in use. |
| `DB_URL` | Root `.env.example` | JDBC URL for Spring Boot when it runs on the host. Compose supplies an internal URL using `postgres:5432`. |
| `JWT_EXPIRATION` | `3600` | Access token lifetime in seconds. |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Browser origins allowed to call a separately hosted backend. |
| `VITE_API_BASE_URL` | `/api/v1` in Docker | Compose routes it through Nginx. The standalone Vite example points directly to the backend. |

The frontend and API ports are published in
[`docker-compose.yml`](docker-compose.yml). If you change the published API
port, use the new port for the OpenAPI links and for `baseUrl` in Postman.

If startup fails with a missing secret, check the root `.env` and the names
of the two fields. If PostgreSQL starts but the backend cannot sign in to it,
check whether the project is reusing a volume with a different password.
If the app asks you to sign in after a reload, use the account you already
created. Its transaction history stays in PostgreSQL.

## Screenshots

### Desktop

![Desktop transaction history with date filters and pagination](docs/screenshots/transactions-desktop.jpg)

### Mobile

![Mobile transaction history with one transaction expanded](docs/screenshots/transactions-mobile.jpg)

## What to try

| Check | What you should see |
| --- | --- |
| Register an account | The transaction history opens with an empty state. |
| Save a transaction | The dialog closes after the save, and the history refreshes. |
| Enter an invalid amount or IBAN | The form shows a message next to the relevant field. |
| Sort or change the page size | The API returns an updated page ordered by date or amount. |
| Apply and clear a date range | The history updates, and both selected calendar days are included in UTC. |
| Sign out and register a second account | The second account has its own empty history. Signing back into the first account restores its entries. |

For a quick transaction, use an amount of `150.50`, currency `EUR`, a short
description such as `Invoice payment`, and the example IBAN
`DE89370400440532013000` documented in OpenAPI. To try pagination, save at
least six entries and choose **5** as the page size. Use different amounts so
the order is easy to compare when switching between sort options.

You can apply today's UTC date as both ends of the filter to show entries
created today. Pick an earlier range to see the empty result, then clear the
filter to return to the full history for that account.

To try the responsive layout, narrow the browser window or use its mobile
preview. The desktop table becomes a list with expandable rows. Amount and date
stay visible alongside the description. Expanding a row shows the full
description, the time in UTC, and the counterparty IBAN.

The transaction form uses field labels and inline feedback. You can open the
form and move through its fields with the keyboard. The dialog can be closed
with Escape while it is idle, and its close action is disabled while a save
is in progress.

## Architecture

The browser runs a Vue application served by Nginx. The frontend calls the
relative path `/api/v1`, and Nginx forwards those requests to Spring Boot.
Spring Security resolves the authenticated account, and Spring Data JPA reads
and writes transactions in PostgreSQL.

```mermaid
flowchart LR
    Browser["Browser with Vue 3"]
    Nginx["Nginx · frontend"]
    API["Spring Boot · REST API"]
    Database[("PostgreSQL")]

    Browser -->|Page and API requests| Nginx
    Nginx -->|Proxy /api/v1| API
    API -->|Spring Data JPA| Database
```

| Layer | Main tools | Responsibility |
| --- | --- | --- |
| Frontend | Vue 3, TypeScript, Vite, Tailwind CSS | Authentication screens, transaction form and responsive history |
| API | Java 21, Spring Boot, Spring Security, Spring Data JPA | REST endpoints, authentication, validation and user-scoped queries |
| Storage | PostgreSQL 16, Flyway | Persistent data, integrity constraints, migrations and index |
| Local runtime | Docker Compose, Nginx | Builds and runs the stack, serves the frontend and proxies API requests |

### Backend

- **Controllers** handle HTTP requests, validate incoming DTOs, and return
  response DTOs. The API exposes defined fields from the contract and keeps
  persistence entities internal.
- **Services** handle registration, authentication, transaction creation, and
  history retrieval. The service layer defines the transaction boundaries.
- **Repositories** use Spring Data JPA for persistence and user-scoped paginated
  queries.
- **Security and error handlers** check tokens before protected requests reach
  the controllers and convert failures into consistent HTTP responses.

### Frontend

Vue Router controls navigation between registration, login, and the protected
transaction view. The shared Axios client adds the session token to protected
requests and passes API errors to the views through a common error format.

Pinia keeps the session in memory. TanStack Vue Query manages the transaction
history, including loading and refreshing pages. Its cache keys include the
user and the current page, sort, and filters. When the session ends, the
frontend clears the cached data.

The dashboard uses shared inputs, feedback messages, pagination, and a native
dialog for the transaction form. It shows distinct loading, empty, and error
states so the user can tell whether the request is pending, the filter returned
no records, or the history could not be loaded.

The filters are applied when the user submits a complete date range. While the
history is loading, its controls prevent navigation based on an outdated result
count. The displayed total comes from the API and describes the entire filtered
result, including other pages.

### How a transaction is saved

1. The form checks the input and shows any validation errors inline.
2. Axios sends the transaction to the API with the current Bearer token.
3. Spring Security validates the token. The controller validates the request
   and identifies the owner from the token's subject.
4. The service saves the transaction in PostgreSQL and the API returns
   `201 Created`.
5. Vue Query refreshes the active history for that user. The current page,
   sort, and date filters still determine whether the new entry appears there.

## Project structure

| Location | What to look for |
| --- | --- |
| [`frontend/src/views/`](frontend/src/views/) and [`components/`](frontend/src/components/) | Login, registration, dashboard, and reusable UI |
| [`frontend/src/hooks/`](frontend/src/hooks/) and [`services/`](frontend/src/services/) | Transaction queries and mutations, API calls, and Axios interceptors |
| [`frontend/src/stores/`](frontend/src/stores/) and [`router/`](frontend/src/router/) | Session lifecycle and protected navigation |
| [`backend/src/main/java/`](backend/src/main/java/dev/angelaraoz/secureledger/) | Spring Boot code grouped by `auth`, `transaction`, `user`, and supporting packages |
| [`db/migration/`](backend/src/main/resources/db/migration/) | Versioned SQL for the tables and index |
| [`docker-compose.yml`](docker-compose.yml) | Local services, ports, and database volume |
| [`postman_collection.json`](postman_collection.json) | Requests and assertions for checking the API |

## Database design

The schema has two tables. A user can have any number of transactions, and
each transaction must reference one existing user.

| Table | Main fields | Constraints |
| --- | --- | --- |
| `users` | ID, username, password hash | Primary key, unique username, required values |
| `transactions` | ID, owner, amount, currency, description, IBAN, creation time | Owner foreign key, positive amount, required fields, basic format checks |

### Integrity and migrations

The database enforces requirements that must hold for every stored row. It
rejects a transaction with a missing owner, a non-positive amount, a blank
description, or a currency or IBAN whose format is invalid. The API also
validates supported currency codes and IBAN checksums before it attempts to
save a record.

Amounts use Java `BigDecimal` and PostgreSQL `NUMERIC(19,4)`, with up to four
decimal places. Creation time is set by the backend, stored as `TIMESTAMPTZ`,
and used for sorting and filtering.

The transaction form preserves the amount as text while the user edits it so
the original decimal digits can be sent to the API. Currency and IBAN are
normalized to uppercase, and spaces in the IBAN are removed before storage.
The description remains required and is limited to 500 characters.

Flyway runs on startup and applies migrations in order. Hibernate validates
the resulting schema.

| Migration | Purpose |
| --- | --- |
| [V1](backend/src/main/resources/db/migration/V1__create_users_table.sql) | Creates the users table and unique username constraint. |
| [V2](backend/src/main/resources/db/migration/V2__create_transactions_table.sql) | Creates the transactions table, its foreign key, and integrity constraints. |
| [V3](backend/src/main/resources/db/migration/V3__create_transaction_indexes.sql) | Adds the index used for looking up a user's history by date. |

### History lookup

The composite index on `(user_id, created_at DESC, id DESC)` supports
user-scoped history queries with a date range and the default newest-first
order. The query breaks ties by ID so rows have a consistent order when they
share the same amount or creation time.

The API filters and sorts the full matching result in PostgreSQL and returns
one page with pagination metadata. The default page size is 10, with a
maximum of 50. Changing the filter, sort, or page size in the UI returns to the
first page.

## Security

### Authentication and ownership

Passwords are hashed with BCrypt before storage. Login returns a generic
`401` for invalid credentials. Registration checks username uniqueness
through a database constraint, so two concurrent requests cannot create the
same username.

The API also checks the size of UTF-8 passwords against BCrypt's 72-byte
limit. A password can fit the public character limit and still exceed the
byte limit if it contains multi-byte characters.

Registration and login return an access token. Spring Security validates
the HS256 signature, issuer, and expiration on protected requests. The
default token lifetime is one hour and can be set through `JWT_EXPIRATION`
in seconds.

The transaction API takes the user ID from the verified token. Creation
associates the new transaction with that user, and all history queries
include the same ownership condition. Vue Router redirects signed-out
users to login. The backend enforces access independently of the UI.

### Input and error handling

The frontend validates form fields for immediate feedback. The backend
enforces the request rules, including amount precision, allowed currencies,
description length, IBAN checksum, and date and pagination parameters.
PostgreSQL enforces the constraints that protect stored data.

The API returns Problem Details with an HTTP status and, for applicable
validation failures, a map of field names to messages. The frontend uses
that map to show validation feedback and gives the user a general error
message when a failure is unrelated to a field.

| Status | Cases to look for |
| --- | --- |
| `400` | Invalid history query, such as an incomplete or reversed date range. |
| `401` | Invalid login credentials or a protected request without a valid token. |
| `409` | Registration with an existing username. |
| `422` | Request body validation, such as an invalid amount or IBAN. |

### Session and local network

The frontend keeps the JWT in memory and sends it in the
`Authorization: Bearer <token>` header. The session and cached history
are cleared on sign-out or expiration. Reloading the page starts a fresh
frontend session, so the user signs in again.

Compose publishes the frontend, backend, and database on the host loopback
interface. The web app uses one origin through Nginx. For separate frontend
development, `CORS_ALLOWED_ORIGINS` controls which browser origins can
call the API directly, and [`frontend/.env.example`](frontend/.env.example)
shows the direct backend URL.

The default host ports are `3000` for the app, `8080` for the API, and `5433`
for PostgreSQL. The backend uses the separate internal Docker address to reach
PostgreSQL. The backend and frontend only need to coordinate on the API path
and URL, and the database password stays on the server side.

## API and Postman

The running backend exposes the OpenAPI 3.0 specification as
[JSON](http://localhost:8080/v3/api-docs) and
[YAML](http://localhost:8080/v3/api-docs.yaml). Use it for request fields,
response schemas, query parameters, and error contracts.

| Method | Route | Authentication | Success |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Public | `201` and an access token |
| `POST` | `/api/v1/auth/login` | Public | `200` and an access token |
| `POST` | `/api/v1/transactions` | Bearer token | `201` and the saved transaction |
| `GET` | `/api/v1/transactions` | Bearer token | `200` and one page of history |

### Date filters and sorting

The default order is newest first. The API also accepts sorting by amount
and supports ascending and descending order for either field. The page
index starts at zero.

| Query parameter | Behavior |
| --- | --- |
| `page` | Defaults to `0`, the first page. |
| `size` | Defaults to `10` and accepts values from `1` to `50`. |
| `sort` | Defaults to `createdAt,desc`. Use `createdAt` or `amount` with `asc` or `desc`. |
| `startDate` and `endDate` | Optional UTC timestamps supplied together. |

The API expects both date bounds as UTC timestamps when filtering. It includes
records at the start boundary and excludes records at the end boundary. The
UI converts the two selected calendar dates to the start of the first date
and the start of the day after the last date. That includes both selected
dates in the results.

For example, selecting November 1 through November 30 includes transactions
from November 1 at midnight UTC up to December 1 at midnight UTC. The same
rule works when the start and end dates selected in the UI are the same day.
An API client sends both timestamp bounds explicitly. Unknown or repeated
query parameters return `400`.

### Run the Postman collection

1. Start the app and make sure the OpenAPI link above is reachable.
2. Import [`postman_collection.json`](postman_collection.json) into Postman.
3. Run the full collection in its defined order. Its default API base URL is
   `http://127.0.0.1:8080/api/v1`.

The collection generates local test credentials, captures a JWT, and reuses it
for protected requests. It creates a user and a transaction that remain in the
local database.

| Folder | Requests | Coverage |
| --- | ---: | --- |
| Authentication | 2 | Registration and login |
| Transactions | 6 | Create, list, paginate, sort by date or amount, and filter by date |
| Error Scenarios | 6 | Wrong password, duplicate username, missing token, invalid amount, invalid IBAN, and invalid date range |

The collection checks response statuses and selected response fields. To check
isolation between accounts in the UI, follow the second-account check in
[What to try](#what-to-try).

Run the authentication folder before the transaction folder when running
requests individually. The transaction calls reuse the token from login,
and the history checks use the transaction created earlier in the collection.
The date-range request prepares its own time window. OpenAPI is available
before you create an account.

## Technical decisions

**Separate session state from server data.** Pinia handles whether a user is
signed in and when the token expires. Vue Query handles which transaction
history page is loaded and when it should refresh. This keeps login and logout
separate from pagination and background requests.

**Keep decimal amounts exact through display.** Java and PostgreSQL use
decimal types. The API returns `amountExact` as a decimal string alongside
the numeric `amount` field. This lets the frontend display all stored digits
without rounding them through JavaScript's number representation.

**Refresh after a confirmed save.** Creation waits for the backend result
before refreshing the history. Automatic retry is disabled for creation
because a network timeout can happen after PostgreSQL saved the entry.
The UI asks the user to check the history before trying again.

**Use the database for the work of listing transactions.** The repository
queries with the current user's ID, filter, sort, and page. This gives every
client the same ordering and keeps the browser from loading and storing an
entire history to display one page. The index is designed for date-based
access. The amount option uses the same pageable query with a different sort.

**Serve the browser through one origin.** Nginx serves the compiled Vue
application and proxies `/api/v1` to Spring Boot. It also serves the Vue
entry page for browser routes such as `/transactions`, so direct links work.
Postman can still use the backend's local port directly.

**Build the frontend and backend in Docker.** Multi-stage builds separate
compilation from the runtime images. The backend image runs the Java
application as a non-root user. The frontend image runs Nginx with the
compiled static files. The Maven Wrapper and npm lockfile supply the build's
tooling and pinned frontend dependency resolution.

## Known limitations and next steps

These are the main trade-offs for the current scope of recording and
reviewing transactions.

- **Session persistence.** Reloading requires sign-in again. Signing out clears
  the client session, while an issued token can remain valid until it expires.
  A follow-up would be a persistent session using an `HttpOnly` cookie with
  CSRF protection.
- **Safe retries.** After a timeout the user must check whether the transaction
  was saved. An idempotency key would let the API recognize a repeat of the
  same submission and return the original result.
- **Amounts in different currencies.** Amount sorting compares the nominal
  values as entered. A reporting feature would need to group totals by currency or
  define an exchange-rate policy.
- **Account-isolation coverage.** Postman covers protected routes and common
  validation failures. The two-account check is manual. A useful next
  automated check would create distinct transactions for two users and verify
  that each authenticated history contains only that user's records.
- **Very large histories.** Offset pagination is simple to use with numbered
  pages and a total count. If measurements show slow deep pages, a cursor
  based on creation time and ID would be a next step for the default order.

The Compose configuration is meant for evaluation on the local machine. A
deployment to a shared environment would need HTTPS and separate environment
secrets. The database can stay on the private container network for that setup.

## Author

Angel Araoz · [Portfolio](https://angelaraoz.dev) ·
[LinkedIn](https://www.linkedin.com/in/angel-araoz/)
