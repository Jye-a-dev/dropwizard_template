## Summary

<!-- Describe what this PR changes and why. -->

## Type of Change

- [ ] `feat`: New feature or module
- [ ] `fix`: Bug fix
- [ ] `refactor`: Code refactoring without functional changes
- [ ] `docs`: Documentation updates
- [ ] `chore`: Build, tooling, or configuration updates

## Checklist

- [ ] Code follows Package-by-Feature (`modules/<feature>/`) and thin `AppApplication`
- [ ] Uses `jakarta.*` only (no `javax.*`) and Java 21 `record` DTOs with `@Valid`
- [ ] All endpoints include OpenAPI v3 `@Tag`, `@Operation`, and `@SecurityRequirement`
- [ ] Verified `npm run format`, `npm run lint`, `npm run type-check`, and `npm run build`
- [ ] Confirmed `/docs`, `/docs-json`, `/api/health`, and affected endpoints work locally
