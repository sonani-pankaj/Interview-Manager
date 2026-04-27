# Interview Manager — GitHub Copilot Project Instructions

These instructions are **always active** for every AI coding session in this project.
All changes, enhancements, and bug fixes must comply with these rules.

---

## Tech Stack (Pinned Versions — Do NOT upgrade without a CHANGELOG entry)

| Component | Version |
|-----------|---------|
| Java | 21 |
| Spring Boot parent | 3.5.14 |
| Build tool | Gradle 9.4.0 (Groovy DSL) |
| Spring AI BOM | 1.0.0 |
| Spring AI Ollama artifact | `org.springframework.ai:spring-ai-starter-model-ollama` |
| Thymeleaf Layout Dialect | `nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect:4.0.1` |
| H2 Database | Spring Boot managed |
| MS SQL JDBC Driver | `com.microsoft.sqlserver:mssql-jdbc:13.4.0.jre11` |
| Bootstrap | 5 (CDN only — no npm) |

---

## Package & Naming Conventions

- Root package: `com.interviewmanager`
- Sub-packages: `.domain`, `.repository`, `.service`, `.controller`, `.dto`, `.config`
- Entity classes: PascalCase, no suffix (e.g., `Question`, `InterviewSession`)
- Repository interfaces: `<Entity>Repository`
- Service classes: `<Entity>Service`
- Controller classes: `<Entity>Controller`
- DTOs: descriptive name with `Request`/`Response` suffix where applicable

---

## Mandatory Coding Rules

### Java
- **No Lombok** — write explicit getters, setters, constructors
- **No MapStruct** — write explicit mapping in service layer
- Use `jakarta.*` imports (Spring Boot 3), never `javax.*`
- All entities must use `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- Use `Long` (not `long`) for entity IDs to allow null checks

### Spring Data JPA
- **Never set `spring.jpa.database-platform` / explicit Hibernate dialect** in application.yml — Spring Boot auto-detects from the JDBC driver
- Use `ddl-auto: update` for development, `validate` for production profiles
- Long string fields: always annotate with `@Column(columnDefinition = "TEXT")`
- Hint lists: always use `@ElementCollection` on a `List<String>`

### Spring AI
- **Always inject `ChatClient.Builder`** — never inject a bare `ChatClient` bean directly
- **Never log candidate code or personal data** — treat as PII
- Always wrap ChatClient calls in try/catch for `org.springframework.ai.chat.ChatException`
- Use structured prompt templates (separate system prompt + user prompt)

### Security (OWASP)
- All HTML forms must include Thymeleaf CSRF token: `th:action` automatically includes it
- Never expose stack traces to the UI — use `@ControllerAdvice` for error handling
- Validate all user inputs with `jakarta.validation` annotations at the DTO/entity level
- No `eval()` in JavaScript

---

## Frontend Rules

- Bootstrap 5 via CDN only — no npm, no webpack, no node_modules
- All interactive behaviour via **vanilla JavaScript** — no jQuery, no React, no Vue
- Use `fetch()` API for all AJAX calls; always include `.catch()` error handler
- Debounce any auto-save function (minimum 2 seconds)
- All Thymeleaf templates must extend `layout/base.html` via `layout:decorate`
- No inline `<script>` tags in templates **except** the `<script id="session-data" type="application/json">` data-passing block

---

## Changelog (Mandatory)

- Every feature addition, bug fix, or refactor **must** have a corresponding entry in `CHANGELOG.md`
- Format: [Keep a Changelog 1.0.0](https://keepachangelog.com/en/1.0.0/)
- Sections: `Added`, `Changed`, `Fixed`, `Removed`, `Security`
- Entry format: `- [Phase N] Short description of change`
- Use the `/generate-changelog-entry` prompt for AI-assisted entry generation

---

## AI-Driven Development Workflow

This project is maintained exclusively through AI coding sessions. Follow this workflow for every change:

1. Load the relevant phase skill (e.g., `/phase2-domain`) before making changes
2. Research existing code before adding new code
3. Implement the change following guardrail instructions for the affected file type
4. Add a CHANGELOG.md entry
5. Verify with the checklist in the phase skill

> **Build tool:** Gradle (Groovy DSL). Dependency file is `build.gradle`; wrapper is `gradlew` / `gradlew.bat`. `pom.xml` has been removed.

---

## Database Migration Strategy

- **Development**: H2 in-memory (`jdbc:h2:mem:interviewdb`)
- **Production target**: Microsoft SQL Server
- Migration requires only: change JDBC URL + driver dependency + remove H2 scope
- The commented MS SQL block in `application.yml` is the production template — keep it up to date with any schema changes
