# task-tracker-api

## Общий контекст

- Проект использует Java 17 и Spring Boot 3.4.x с Maven Wrapper.
- Базовый пакет: `com.company.tasktracker`.
- Данные хранятся через Spring Data JPA в настроенной H2-базе.
- Схему БД управляет Liquibase из `src/main/resources/db/changelog/`.
- Команда запуска Maven: `./mvnw`; в Windows — `mvnw.cmd`.

## Границы изменения

- Прикладной Java-код размещай в `src/main/java/com/company/tasktracker`.
- Конфигурацию приложения храните в `src/main/resources/application.yml`.
- Тесты размещай в `src/test/java`.
- Изменяй только файлы, относящиеся к текущей задаче.
- Не меняй зависимости, application-конфигурацию или JPA/Liquibase-технологии без явного запроса.
- Перед добавлением зависимости проверь, можно ли обойтись имеющимися.

## Проверки проекта

- Для модульных проверок используй `./mvnw clean test`.
- Для сборочного артефакта используй `./mvnw package`.
- Полную проверку с JaCoCo запускай командой `./mvnw clean verify`.
- Отчёт покрытия находится в `target/site/jacoco/index.html`.
- Сообщай результат только после фактического выполнения команды.

## Применение локальных инструкций

- Правила прикладного Java-кода находятся в `src/main/java/AGENTS.md`.
- Правила тестов применяются автоматически к `src/test/java/**/*.java` через `.github/instructions/tests.instructions.md`.
- Правила Liquibase применяются к YAML-файлам в `src/main/resources/db/changelog/` через `.github/instructions/liquibase.instructions.md`.
