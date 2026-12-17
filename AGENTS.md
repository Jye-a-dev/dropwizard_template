# AI Coding Rules — Dropwizard Java 21 Template

## Architecture & Package-by-Feature
- Keep `AppApplication` and `AppConfiguration` thin; wire modules, filters, and bundles only.
- Place new features under `src/main/java/com/template/modules/<feature>/` with `resources/`, `services/`, `dto/`, and `models/`.
- Put shared responses, filters, mappers, and OpenAPI setup in `common/`; put env validation in `config/EnvConfig.java`.
- Wrap all API responses and errors in `ApiResponse<T>(success, data, message, timestamp)`.

## Java 21 & Jakarta REST Standards
- Target Java 21 LTS; prefer `record` for DTOs, `ApiResponse`, and immutable models.
- Use `jakarta.*` namespaces exclusively (`jakarta.ws.rs.*`, `jakarta.validation.*`, `jakarta.servlet.*`, `jakarta.annotation.*`).
- Validate every request DTO with `@Valid` + `@NotNull` and Jakarta Bean Validation annotations (`@NotBlank`, `@Size`, etc.).
- Never hardcode ports (`8080`, `8081`) or secrets; read runtime values via `EnvConfig` and `config.yml` substitutions.
- Propagate `X-Request-ID` via `RequestIdFilter` and keep structured JSON logging intact.

## Mandatory OpenAPI v3 Annotations
- Annotate every JAX-RS resource class and endpoint method with OpenAPI v3 (`io.swagger.v3.oas.annotations.*`):
  - `@Tag` on every resource class.
  - `@Operation(summary = ..., description = ...)` on every endpoint method.
  - `@SecurityRequirement(name = "BearerAuth")` on protected resources/endpoints.
- Keep Swagger UI accessible at `/docs` and OpenAPI JSON at `/docs-json` (and `/openapi.json`).

## Forbidden Patterns
- NEVER import `javax.*` for REST, Servlet, Validation, or Annotations.
- NEVER use legacy Swagger 1.x/2.x (`io.swagger.annotations.*` or `/api-docs`).
- NEVER build monolithic `Application` classes containing business logic, SQL, or inline handlers.
- NEVER skip `npm run format`, `npm run lint`, `npm run type-check`, or `npm run build` before finishing changes.

## Quality & Verification Commands
- Format: `npm run format` (Windows PowerShell: `npm.cmd run format`)
- Type-check: `npm run type-check`
- Lint: `npm run lint`
- Full build + tests: `npm run build`
