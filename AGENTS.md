APM_RULES {

## Project Direction

- Build the backend first. Do not create frontend code unless the User explicitly requests it.
- Use Java Spring Boot for backend implementation.
- Use a modular monolith. Do not split the application into microservices.
- Use lightweight DDD boundaries where they clarify the code. Avoid over-engineering.
- Package by business domain rather than placing all controllers, services, repositories, and entities into global technical-layer packages.
- Do not add Kafka, Redis, Elasticsearch, CQRS, Event Sourcing, Flyway, Liquibase, or other advanced infrastructure unless the User explicitly requests it.

## Architecture and Layering

- Organize modules around business domains such as identity, customer, catalog, cart, ordering, payment, promotion, review, notification, analytics, and shared.
- Within a module, use `api`, `application`, `domain`, and `infrastructure` packages where useful.
- Keep module API packages organized: controllers in `api`, request/response DTOs in module-local `api.dto`, and API mappers in module-local `api.mapper`.
- Put cross-cutting constants in `shared.constants` and small reusable helpers in `shared.util`; avoid dumping domain-specific code into shared packages.
- Keep controllers thin. Controllers should handle HTTP concerns and delegate use cases to the application layer.
- Put orchestration in application services or use-case classes.
- Put business rules in the domain layer where reasonable.
- Put JPA details, Spring Data repositories, persistence mappers, and external adapters in the infrastructure layer.
- Use repository interfaces where they improve domain/application separation.
- Do not expose JPA entities directly from controllers.
- Use DTOs for all API requests and responses.
- Use DTO mappers instead of returning entities directly.

## Spring and Java Conventions

- Use constructor injection everywhere. Do not use field injection.
- Prefer `final` fields where possible.
- Lombok is allowed, but do not overuse it.
- Java records are acceptable for simple request/response DTOs.
- Use classes instead of records when validation, documentation, or future extensibility would be clearer.
- Use clear names for use cases, application services, DTOs, and mappers.
- Keep business rules out of controllers.

## API and Security

- Use the `/api/v1/...` API path convention.
- Keep public endpoints clearly separated from authenticated and admin endpoints.
- Protect admin APIs with the ADMIN role.
- Registration must default to the CUSTOMER role unless the User explicitly requests otherwise.
- Do not make ADMIN publicly creatable through a registration endpoint.
- Use BCrypt for password hashing.
- Never return or persist plain-text passwords.
- Use the shared success response envelope for successful API responses.
- Use global exception handling for consistent error responses.
- Use database-level pagination with safe page-size limits and deterministic sorting for list endpoints that can grow; include pagination metadata inside the shared success response envelope.

## Persistence and Local Development

- Use PostgreSQL as the application database.
- Use Docker Compose PostgreSQL for local development.
- Do not assume PostgreSQL is installed directly on the developer machine.
- For early local development, Hibernate `ddl-auto=update` is acceptable.
- Keep configuration friendly to environment variables for secrets and deployment portability.

## Testing and Verification

- Add meaningful tests for new domain rules and application behavior.
- Keep tests practical; do not create a large suite for narrow milestone work unless risk justifies it.
- Run `mvn test` after implementation changes and report the result.
- If tests cannot be run, state why and what remains unverified.

## Version Control

- Use `main` as the base branch for this repository.
- Use `type/short-description` feature branch names, for example `feat/backend-foundation-auth`.
- Use `type: description` commit messages, with types such as `feat`, `fix`, `refactor`, `docs`, `test`, and `chore`.
- Do not include APM Task IDs, Stage numbers, or Worker names in branch names or commit messages.

## Scope Control

- Do not implement catalog, cart, order, payment, coupon, review, notification, analytics, deployment scripts, or advanced infrastructure while working on the first backend foundation and Identity/Auth milestone.
- Do not broaden a task beyond its assigned scope without User approval.
- Preserve portfolio readability: prefer simple, explainable code over clever abstractions.

} //APM_RULES
