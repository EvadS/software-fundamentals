# task-tracker-api

REST API for task management built with Java 17 and Spring Boot 3.4.x.

## Technology Stack

- Java 17
- Spring Boot 3.4.x
- Maven Wrapper
- Spring Web
- Bean Validation
- Spring Boot Actuator
- Spring Data JPA and H2
- Liquibase
- JaCoCo
- JUnit 5 and MockMvc

## Progress

- [x] Step 1: In-memory task API and base `AGENTS.md`
- [x] Step 2: JPA and persistent task storage
- [ ] AGENTS.md optimization
- [x] Step 3: Liquibase migrations
- [x] Step 4: JaCoCo coverage
- [ ] Step 5: Path instructions and local `AGENTS.md`
- [ ] Step 6: Agent Skills and MCP
- [ ] Step 7: Cloud Coding Agent and pull request review
- [ ] Step 8: Organization-level configuration

## Step 1 Structure

```text
src/main/java/com/company/tasktracker/
├── controller
├── service
├── dto
└── exception