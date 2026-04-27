---
description: "Use when modifying application.yml, application.properties, or any Spring configuration files. Covers H2/MS SQL dialect-agnostic strategy, ddl-auto, and Ollama config."
applyTo: "src/main/resources/**/*.yml"
---

# JPA & Database Configuration Guardrails

## Dialect Rule (CRITICAL)

**Never set `spring.jpa.database-platform` or any Hibernate dialect property.**

Spring Boot 3 auto-detects the correct dialect from the JDBC driver. This is what enables seamless H2 → MS SQL migration.

```yaml
# CORRECT — no dialect specified
spring:
  jpa:
    hibernate:
      ddl-auto: update

# WRONG — locks to a specific database
spring:
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect  # NEVER DO THIS
```

## H2 Active / MS SQL Commented

The `application.yml` structure must always follow this pattern:

```yaml
# ===== DEVELOPMENT (H2 in-memory) =====
spring:
  datasource:
    url: jdbc:h2:mem:interviewdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:

# ===== PRODUCTION TARGET (MS SQL Server) — uncomment and fill to switch =====
# spring:
#   datasource:
#     url: jdbc:sqlserver://YOUR_SERVER:1433;databaseName=interviewdb;encrypt=true;trustServerCertificate=false
#     driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
#     username: ${DB_USERNAME}
#     password: ${DB_PASSWORD}
```

## ddl-auto Strategy

| Profile | Value | Reason |
|---------|-------|--------|
| dev (default) | `update` | Schema evolves automatically |
| prod | `validate` | Fail fast if schema mismatch |

Never use `create-drop` in any long-lived environment.

## Ollama Configuration

```yaml
spring:
  ai:
    ollama:
      base-url: ${OLLAMA_BASE_URL:http://localhost:11434}
      chat:
        options:
          model: ${OLLAMA_MODEL:codellama}
          temperature: 0.3
```

- Always read `base-url` from environment variable with a localhost default
- Always read model name from environment variable so Docker Compose can override it

## Checklist Before Committing a Config Change

- [ ] No explicit `database-platform` or `dialect` property
- [ ] H2 block is active; MS SQL block is commented
- [ ] `ddl-auto: update` for dev
- [ ] Ollama `base-url` uses `${OLLAMA_BASE_URL:http://localhost:11434}` pattern
- [ ] No passwords or secrets in plain text (use env vars)
- [ ] CHANGELOG.md updated
