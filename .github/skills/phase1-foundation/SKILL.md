---
name: phase1-foundation
description: "Use when: adding a new Spring Boot dependency, changing application.yml, modifying pom.xml, or adjusting the project foundation. Covers BOM compatibility checks, H2 console verification, and changelog requirements."
---

# Phase 1 — Project Foundation Skill

## When to Use
- Adding or updating a Maven dependency in `pom.xml`
- Modifying `application.yml` or any Spring Boot configuration
- Changing Spring Boot parent version
- Troubleshooting startup failures

## Procedure

### 1. Before Adding Any Dependency
- Check if the dependency is already managed by the Spring Boot BOM or Spring AI BOM
- If managed: omit the `<version>` tag
- If NOT managed: pin the version explicitly and add a comment with the date added

### 2. Adding a Spring AI Component
- All Spring AI artifacts must be under the `spring-ai-bom:1.0.0` import
- Use artifact: `org.springframework.ai:spring-ai-starter-model-ollama`
- Never use the old artifact name `spring-ai-ollama-spring-boot-starter`

### 3. Modifying application.yml
- Follow `jpa-migration.instructions.md` — no explicit dialect
- Keep H2 active, MS SQL commented
- Any new env variable must have a `${VAR_NAME:default}` fallback

### 4. Verification Steps
After any `pom.xml` or `application.yml` change:
```
mvn spring-boot:run
```
- App starts on port 8080 ✓
- H2 console reachable at `http://localhost:8080/h2-console` ✓
- No ClassNotFoundException or BeanCreationException ✓

### 5. Update CHANGELOG.md
Add entry under `[Unreleased]` or create new version section:
```markdown
### Added
- [Phase 1] <description of change>
```

## Reference Files
- [pom.xml](../../pom.xml)
- [application.yml](../../src/main/resources/application.yml)
- [jpa-migration.instructions.md](../instructions/jpa-migration.instructions.md)

## Checklist
- [ ] BOM manages version (no duplicate version tags)
- [ ] App starts cleanly after change
- [ ] H2 console still accessible
- [ ] CHANGELOG.md updated
