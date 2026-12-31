# LedgerFlow

A digital wallet and peer-to-peer payment ledger backend built with Spring Boot.

## Features

- User registration with automatic wallet creation
- JWT login and protected APIs
- Add money and transfer money to another user by phone number
- Double-entry ledger: every money movement records a DEBIT and a CREDIT
- Idempotent transfers: retrying a request does not move money twice
- Pessimistic row locking, with transfer locks taken in ID order to prevent deadlocks
- Paginated transaction history
- Interactive API documentation with Swagger UI
- Database migrations with Flyway
- Unit, controller and integration tests

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 |
| Security | Spring Security, JWT (jjwt) |
| Data | Spring Data JPA, Hibernate, MySQL, Flyway |
| API Docs | OpenAPI, Swagger UI (springdoc) |
| Testing | JUnit, Mockito, MockMvc |
| Deployment | Docker, Docker Compose |

## Project Structure

Modular monolith, packaged by feature:

```
com.ledgerFlow
├── auth      # registration and login
├── user      # user profile
├── wallet    # balance, add money, transfer
├── ledger    # transactions and ledger entries
└── common    # security, exceptions, health check
```

## Run with Docker

Requirement: Docker Desktop.

1. Clone the repository

   ```bash
   git clone https://github.com/piyush1-ai/Payment-Ledger-Flow.git
   cd Payment-Ledger-Flow
   ```

2. Copy `.env.example` to `.env` and set your values. `JWT_SECRET` must be a Base64 string of at least 32 bytes.

3. Start the app and database

   ```bash
   docker compose up --build
   ```

4. Check that it is running: http://localhost:8080/api/v1/health

Stop with `docker compose down`. Adding `-v` also deletes the database data.

## API Documentation

With the app running, open http://localhost:8080/swagger-ui/index.html

To call protected APIs, log in, copy the `accessToken`, click **Authorize** and paste it.

## API Endpoints

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| GET | `/api/v1/health` | Health check | No |
| POST | `/api/v1/auth/register` | Register a user | No |
| POST | `/api/v1/auth/login` | Log in and get a token | No |
| GET | `/api/v1/users/me` | Current user | Yes |
| GET | `/api/v1/wallets/me` | Wallet balance and status | Yes |
| POST | `/api/v1/wallets/me/add-money` | Add money | Yes |
| POST | `/api/v1/wallets/me/transfer` | Transfer money | Yes |
| GET | `/api/v1/wallets/me/transactions?page=0&size=10` | Transaction history | Yes |

For protected endpoints, send the header `Authorization: Bearer <token>`.

## Sample Requests

Register:

```json
{
  "fullName": "Test User",
  "email": "test@example.com",
  "phoneNumber": "9876543210",
  "password": "password123"
}
```

Log in:

```json
{
  "email": "test@example.com",
  "password": "password123"
}
```

Add money:

```json
{
  "amount": 1000.00
}
```

Transfer (also send an `Idempotency-Key` header with a unique value per payment):

```json
{
  "recipientPhone": "9123456780",
  "amount": 250.00
}
```

## Design Decisions

- **Money as `BigDecimal`** avoids floating-point rounding errors.
- **Ledger entries** keep a history of how each balance changed.
- **Idempotency key:** the same key with the same amount and recipient moves no money again. Reusing it with different details returns `409 Conflict`.
- **Locking:** wallet rows are locked while balances change, so concurrent requests cannot overwrite each other.

## Running Tests

Tests need MySQL on `localhost:3306`, with the `DB_USERNAME` and `DB_PASSWORD` environment variables set.

```bash
./mvnw test
```