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
export APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

`JWT_ACCESS_TOKEN_EXPIRATION` uses Java duration format, such as `PT30M`, `PT1H`, or `PT8H`.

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

Get current profile:

```bash
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <access-token>"
```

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
- `identity` contains API, an application service contract/implementation, domain, and infrastructure code for registration, login, JWT authentication, and current-profile lookup.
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

The focused test set covers CUSTOMER registration defaults, duplicate email rejection, BCrypt storage behavior, invalid login rejection, JWT login/current-profile flow, public auth endpoint access, authenticated `/api/v1/users/me`, and validation error envelopes.
