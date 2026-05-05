# Food Ordering Backend

Backend-first Spring Boot API for a single-store food and drink ordering system. The application is a modular monolith with domain packages for identity, customer addresses, catalog, cart, ordering, payment, promotion, reviews, notifications, analytics, and shared infrastructure.

## Stack

- Java 21
- Spring Boot 3
- Spring Web, Spring Security, Spring Data JPA, Bean Validation
- PostgreSQL for local/runtime persistence
- H2 only for automated tests
- Springdoc OpenAPI / Swagger UI
- Maven
- Docker Compose for local PostgreSQL

## Local Setup

Start PostgreSQL:

```bash
docker compose up -d
```

The included `docker-compose.yml` starts PostgreSQL 16 with:

- Database: `food_ordering`
- Username: `foodapp`
- Password: `foodapp`
- Host port: `5433`
- JDBC URL: `jdbc:postgresql://localhost:5433/food_ordering`

Run the backend:

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080` by default.

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Configuration

Local defaults live in `src/main/resources/application.yml`. Override them with environment variables outside local development:

```bash
export SERVER_PORT=8080
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/food_ordering
export SPRING_DATASOURCE_USERNAME=foodapp
export SPRING_DATASOURCE_PASSWORD=foodapp
export SPRING_JPA_HIBERNATE_DDL_AUTO=update
export JWT_SECRET=replace-with-a-long-random-secret-at-least-32-bytes
export JWT_ACCESS_TOKEN_EXPIRATION=PT1H
export REFRESH_TOKEN_EXPIRATION=P14D
export PASSWORD_RESET_TOKEN_EXPIRATION=PT15M
export APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

Token expiration values use Java duration format, such as `PT15M`, `PT1H`, `PT8H`, or `P14D`.

For early local development, Hibernate `ddl-auto=update` is used by default. Use a stricter value such as `validate` outside disposable local environments.

## Architecture

The code is organized by business domain under `com.foodordering`:

- `identity`: registration, login, refresh tokens, logout, password reset, JWT-backed user lookup, current profile.
- `customer`: customer address management.
- `catalog`: public and admin category/product/variant/topping management.
- `cart`: authenticated customer cart operations.
- `ordering`: order creation from cart, order history, admin order status management, order item/address/discount snapshots.
- `payment`: COD payment persistence and admin payment status changes.
- `promotion`: coupon validation, coupon usage history, admin coupon management.
- `review`: product reviews for completed purchases and public review listing.
- `notification`: order-status notifications and read/unread workflows.
- `analytics`: admin revenue, order status, best-selling product, and customer statistics.
- `shared`: API response envelope, pagination response, exception handling, security, OpenAPI, constants, utilities, and configuration.

Modules use `api`, `api.dto`, `api.mapper`, `application`, `application.impl`, `domain`, and `infrastructure` packages where they add clarity. Controllers stay thin, return DTOs through `ApiResponse`, and delegate orchestration to application services. JPA entities and Spring Data repositories stay in infrastructure packages.

This repository intentionally avoids microservices and advanced infrastructure such as Kafka, Redis, Elasticsearch, CQRS, Event Sourcing, Flyway, and Liquibase.

## Authentication And Admin Access

Public registration always creates CUSTOMER users. There is no public ADMIN registration endpoint.

To create a local ADMIN account safely:

1. Register a user through `POST /api/v1/auth/register`.
2. Promote that API-created user in PostgreSQL:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE email = 'admin@example.com';
```

Do not insert users manually with raw passwords. Password hashes should be created through the API so BCrypt is applied.

Admin APIs live under `/api/v1/admin/**` and are protected by the shared Spring Security rule requiring the ADMIN role.

## API Overview

Representative endpoint groups:

- Authentication: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout`, `POST /api/v1/auth/forgot-password`, `POST /api/v1/auth/reset-password`
- Current user: `GET /api/v1/users/me`, `PATCH /api/v1/users/me`
- Customer addresses: `GET/POST /api/v1/customers/me/addresses`, `PUT/DELETE /api/v1/customers/me/addresses/{addressId}`, `PATCH /api/v1/customers/me/addresses/{addressId}/default`
- Public catalog: `GET /api/v1/catalog/categories`, `GET /api/v1/catalog/products`
- Admin catalog: `/api/v1/admin/catalog/categories`, `/api/v1/admin/catalog/products`, product variants, product toppings
- Cart: `GET /api/v1/cart`, `POST /api/v1/cart/items`, `PATCH /api/v1/cart/items/{itemId}`, `DELETE /api/v1/cart/items/{itemId}`
- Orders: `POST /api/v1/orders`, `GET /api/v1/orders`, `GET /api/v1/orders/{orderId}`, `PATCH /api/v1/orders/{orderId}/cancel`
- Admin orders and payments: `GET /api/v1/admin/orders`, `PATCH /api/v1/admin/orders/{orderId}/status`, `PATCH /api/v1/admin/orders/{orderId}/payment-status`
- Coupons: `POST /api/v1/coupons/validate`, `GET /api/v1/coupons/usages`, admin coupon CRUD under `/api/v1/admin/coupons`
- Reviews: `POST /api/v1/products/{productId}/reviews`, `GET /api/v1/products/{productId}/reviews`
- Notifications: `GET /api/v1/notifications`, `PATCH /api/v1/notifications/{notificationId}/read`, `PATCH /api/v1/notifications/read-all`
- Admin analytics: `GET /api/v1/admin/analytics/revenue`, `/orders`, `/best-selling-products`, `/customers`

Growable list endpoints use database pagination with safe page-size limits and return pagination metadata through `PageResponse`.

## Response Shapes

Successful responses use the shared envelope:

```json
{
  "success": true,
  "message": "Login successful",
  "data": {}
}
```

Paginated successful responses place pagination metadata inside `data`:

```json
{
  "success": true,
  "message": "Products",
  "data": {
    "items": [],
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0,
    "first": true,
    "last": true
  }
}
```

Errors are returned by the global exception handler:

```json
{
  "timestamp": "2026-04-28T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "email: must be a well-formed email address",
  "path": "/api/v1/auth/register"
}
```

The unauthenticated security entry point uses the same error shape.

## Local API Examples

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

Use the returned JWT access token:

```bash
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <access-token>"
```

List public products:

```bash
curl "http://localhost:8080/api/v1/catalog/products?page=0&size=20"
```

Call an admin analytics endpoint:

```bash
curl http://localhost:8080/api/v1/admin/analytics/revenue \
  -H "Authorization: Bearer <admin-access-token>"
```

Password reset tokens and refresh tokens are stored only as hashes. Because email delivery is not part of this backend, `forgot-password` returns the raw reset token in the API response for local development only.

## Demo Seed Data

A local demo seed script is available at `docs/demo-seed.sql`. It creates:

- One ADMIN account and three CUSTOMER accounts.
- Customer addresses.
- Menu categories for milk tea, hamburgers, fried chicken, and sides.
- Products with variants and optional toppings.
- A few ready-to-test carts.
- Demo coupons.

Import it into the Docker PostgreSQL database after the app has started at least once so Hibernate has created the tables:

```bash
docker exec -i food-ordering-postgres psql -U foodapp -d food_ordering < docs/demo-seed.sql
```

All seeded accounts use this password:

```text
StrongPassword123
```

Useful demo logins:

```text
admin@demo.local
linh@demo.local
minh@demo.local
thao@demo.local
```

## Testing

Run the full test suite:

```bash
mvn test
```

Current coverage includes focused domain/application tests plus Spring Boot integration tests for:

- Registration defaults, duplicate email rejection, BCrypt password storage, login, refresh, logout, password reset, current profile, and validation errors.
- Customer address ownership and default-address behavior.
- Public/admin catalog workflows, validation, pagination, and soft deactivation.
- Cart selection validation, quantity updates, and customer isolation.
- Order creation from persisted cart/catalog/address data, order snapshots, customer order access, admin status transitions, payment status behavior, and cancellation effects.
- Coupon creation, validation, usage persistence, admin management, and customer usage history.
- Review eligibility for completed purchases and public review pagination.
- Notification creation from order changes, listing, and read workflows.
- Admin analytics calculations from persisted users, orders, payments, discounts, and order item snapshots, including ADMIN-only access.

The latest hardening pass validated the suite with `mvn test`: 55 tests, 0 failures.
