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

## Как пользоваться инструкциями Copilot

Файлы инструкций задают правила для агента и помогают сохранять контекст после перерыва:

- Корневой `AGENTS.md` описывает общий контекст проекта, общие границы изменений и команды проверки.
- Вложенный `src/main/java/AGENTS.md` применяется к прикладному Java-коду в `src/main/java/com/company/tasktracker` и описывает пакеты, архитектуру, REST, JPA и стиль Java.
- Файлы `.github/instructions/*.instructions.md` содержат локальные правила. Заголовок `applyTo` привязывает инструкцию к шаблону путей: например, тесты — к `src/test/java/**/*.java`, Liquibase — к `src/main/resources/db/changelog/**/*.{yaml,yml,xml}`.
- Профили в `.github/agents/` задают специализированные режимы: `reviewer` проверяет JPA/H2 и REST без редактирования, `qa` запускает тесты и анализирует JaCoCo-порог, `db-architect` сверяет Liquibase с JPA-моделью.
- Prompt-файлы в `.github/prompts/` сохраняют готовые сценарии. `git-commit-prompt.md` формирует текст коммита по staged/обычным изменениям, а `review-step-2.prompt.md` задаёт ревью JPA/H2-миграции.

### Краткая работа в IntelliJ IDEA

1. Откройте GitHub Copilot Chat и выберите режим `Agent`, если нужно выполнять действия в проекте; для обычного вопроса можно оставить обычный чат.
2. Выберите профиль агента: для read-only ревью — `reviewer`, для JPA/Liquibase — `db-architect`, для тестов — `qa`. В интерфейсе профиля могут называться иначе или открываться через меню плагина.
3. Запустите ревью Git diff: прикрепите изменённые файлы или попросите агента проверить staged и unstaged изменения. Обычно стандартное ревью охватывает только Git diff; для полного аудита явно попросите проверить весь проект, а не только diff.
4. Откройте нужный файл из `.github/prompts/` и передайте его содержимое в чат либо переформулируйте задачу аналогично prompt-файлу. Автоматический запуск prompts зависит от версии и настроек плагина: не считайте его обязательным.
5. Перед итогом уточните у агента, какие `AGENTS.md` и `.instructions.md` он применил к указанным путям. После ответа проверьте фактические изменённые файлы и результаты команд самостоятельно.

## Progress

- [x] Step 1: In-memory task API and base `AGENTS.md`
- [x] Step 2: JPA and persistent task storage
- [ ] AGENTS.md optimization
- [x] Step 3: Liquibase migrations
- [x] Step 4: JaCoCo coverage
- [x] Step 5: Path instructions and local `AGENTS.md`
- [x] Step 6: Agent Skills (`add-crud-entity`, `create-liquibase-migration`) and MCP
- [ ] Step 7: Cloud Coding Agent and pull request review
- [ ] Step 8: Organization-level configuration

## Step 1 Structure

```text
src/main/java/com/company/tasktracker/
├── controller
├── service
├── dto
└── exception