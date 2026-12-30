# task-tracker-api

## Platform

- Java 17 only.
- Spring Boot 3.4.x.
- Maven Wrapper: `./mvnw`.
- Package root: `com.company.tasktracker`.

## Source Layout

- `controller`: REST endpoints and HTTP response handling.
- `service`: use-case logic and service interfaces.
- `dto`: API request/response types.
- `exception`: domain exceptions and REST error handling.

## Data

- The current implementation stores tasks in memory.
- Use `ConcurrentHashMap` for task storage.
- Do not silently substitute storage or persistence technologies.

## Java Rules

- Use Java 17 syntax and APIs.
- Do not add Lombok.
- Do not use `System.out.println`.
- Do not use star imports.
- Use Java `record` for immutable DTO types.
- Use explicit constructors and dependency injection.

## API Rules

- Expose REST resources below `/api`.
- Validate request DTO fields with Jakarta Validation.
- Return `ResponseEntity` for explicit statuses and locations.
- Use `404` for an unknown task.
- Use `400` for invalid request bodies.

## Boundaries

- Modify the application under `src/main/java/com/company/tasktracker`.
- Keep infrastructure settings in `src/main/resources/application.yml`.
- Keep tests under `src/test/java`.
- Do not add database, migration or persistence dependencies during this step.

## Validation

Before finalizing changes, run:

```bash
./mvnw clean test
./mvnw package