# Food Ordering Backend

Backend-first Spring Boot API for a single-store food and drink ordering system. The current milestone contains the backend foundation and Identity/Auth only.

## Requirements

- Java 21
- Maven 3.9+
- Docker and Docker Compose

## Local PostgreSQL

Start PostgreSQL with Docker Compose:

```bash
docker compose up -d
```

Local database settings:

- Database: `food_ordering`
- Username: `foodapp`
- Password: `foodapp`
- Host port: `5433`
- JDBC URL: `jdbc:postgresql://localhost:5433/food_ordering`

## Running the Backend

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080` by default.

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui.html
```

## Configuration

Local defaults live in `src/main/resources/application.yml`. Override secrets and environment-specific values outside local development with environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/food_ordering
export SPRING_DATASOURCE_USERNAME=foodapp
export SPRING_DATASOURCE_PASSWORD=foodapp
export JWT_SECRET=replace-with-a-long-random-secret-at-least-32-bytes
export JWT_ACCESS_TOKEN_EXPIRATION=PT1H
export REFRESH_TOKEN_EXPIRATION=P14D
export PASSWORD_RESET_TOKEN_EXPIRATION=PT15M
export APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

Token expiration values use Java duration format, such as `PT15M`, `PT1H`, `PT8H`, or `P14D`.

## Auth API Examples

Register a customer:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "StrongPassword123",
    "fullName": "Customer One"
  }'
```

Login:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "StrongPassword123"
  }'
```

The login response includes a JWT access token and an opaque refresh token. Refresh tokens are stored only as hashes in the database.

Refresh access token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<refresh-token>"
  }'
```

Logout by revoking a refresh token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/logout \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<refresh-token>"
  }'
```

Get current profile:

```bash
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <access-token>"
```

Update current profile:

```bash
curl -X PATCH http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <access-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Updated Customer"
  }'
```

Request a password reset token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com"
  }'
```

Reset password:

```bash
curl -X POST http://localhost:8080/api/v1/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "resetToken": "<reset-token>",
    "newPassword": "NewStrongPassword123"
  }'
```

Password reset tokens are stored only as hashes. Because email delivery is not part of this milestone, `forgot-password` returns the raw reset token in the API response for local development only. Do not use that response shape in a non-local environment with real users.

Successful responses use this shape:

```json
{
  "success": true,
  "message": "Login successful",
  "data": {}
}
```

Errors use this shape:

```json
{
  "timestamp": "2026-04-28T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "email: must be a well-formed email address",
  "path": "/api/v1/auth/register"
}
```

## Safe Local ADMIN Promotion

There is no public ADMIN registration endpoint. To create a local ADMIN account:

1. Register the user normally through `POST /api/v1/auth/register`.
2. Promote the API-created user in PostgreSQL.

```sql
UPDATE users
SET role = 'ADMIN'
WHERE email = 'customer@example.com';
```

Do not insert users manually with raw passwords. Passwords must be created through the API so BCrypt hashing is applied.

## Architecture Notes

- Modular monolith under base package `com.foodordering`.
- Business-domain packages are used instead of root-level technical-layer packages.
- `identity` contains API, an application service contract/implementation, domain, and infrastructure code for registration, login, refresh tokens, logout, password reset, JWT authentication, and current-profile lookup/update.
- API controllers stay in each module's `api` package, with request/response DTOs under module-local `api.dto` packages and API mappers under module-local `api.mapper` packages.
- `shared.api` contains the success response envelope, `shared.exception` contains global error handling, and `shared.security` contains cross-cutting Spring Security configuration.
- `shared` also contains OpenAPI setup, simple CORS configuration, cross-cutting constants, and small reusable utilities.
- Controllers use DTOs and delegate orchestration to the `AuthService` application contract.
- JPA entities and Spring Data repositories stay in the identity infrastructure layer.

## Tests

Run:

```bash
mvn test
```

The focused test set covers CUSTOMER registration defaults, duplicate email rejection, BCrypt storage behavior, invalid login rejection, JWT login/current-profile flow, refresh token use and revocation, password reset, profile update, public auth endpoint access, authenticated `/api/v1/users/me`, Swagger docs, and validation error envelopes.
