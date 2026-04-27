---
name: phase6-docker
description: "Use when: changing Dockerfile, docker-compose.yml, environment variables, or containerisation strategy. Covers multi-stage builds, no-secrets-in-image rule, Ollama service wiring, and port conflict checks."
---

# Phase 6 — Docker & Containerisation Skill

## When to Use
- Modifying `Dockerfile` or `docker-compose.yml`
- Adding new environment variables to the container
- Adding a new service to docker-compose (e.g., database, redis)
- Troubleshooting container startup or Ollama connectivity
- Updating the `.dockerignore`

## Dockerfile Rules

1. **Multi-stage build required** — never ship JDK in the final image
2. **No secrets in the image** — use environment variables, never hardcode credentials
3. Use `eclipse-temurin:21-jdk-alpine` for build stage, `eclipse-temurin:21-jre-alpine` for runtime
4. Build stage runs `mvn package -DskipTests` — tests are for CI, not image build
5. EXPOSE only the application port (8080)

### Multi-Stage Template
```dockerfile
# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q   # cache deps layer
COPY src ./src
RUN mvn package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## docker-compose.yml Rules

1. `app` service must `depends_on: [ollama]` so Ollama is ready before Spring AI initialises
2. Ollama URL must be injected via environment: `OLLAMA_BASE_URL=http://ollama:11434`
3. Ollama data must be persisted in a named volume (`ollama_data`) so pulled models survive restarts
4. Never hardcode passwords — use `${DB_PASSWORD}` references or `.env` file

### Services Map
| Service | Image | Port | Volume |
|---------|-------|------|--------|
| `app` | build: . | 8080:8080 | — |
| `ollama` | ollama/ollama | 11434:11434 | ollama_data:/root/.ollama |

## .dockerignore Requirements

Must exclude:
```
target/
.git/
.github/
*.md
.mvn/
mvnw
mvnw.cmd
```

## Post-Build Verification

```bash
docker compose up --build
# Check:
# - Both containers healthy
# - http://localhost:8080 → dashboard loads
# - http://localhost:11434/api/tags → Ollama responds
# - POST to AI review → Ollama processes request (requires model to be pulled)
```

Pull model into Ollama container:
```bash
docker compose exec ollama ollama pull codellama
```

## Checklist
- [ ] Multi-stage build (JDK build stage, JRE runtime stage)
- [ ] No secrets hardcoded in Dockerfile or docker-compose.yml
- [ ] `app` depends_on `ollama`
- [ ] `OLLAMA_BASE_URL` env var passed to app service
- [ ] Ollama data in named volume
- [ ] `.dockerignore` excludes `target/` and `.git/`
- [ ] Both containers start cleanly with `docker compose up --build`
- [ ] CHANGELOG.md updated
