---
name: phase3-services
description: "Use when: adding business logic, new service methods, AI integration changes, or DTOs. Covers @Transactional rules, AiCodeReviewService prompt structure, input validation, and DTO mapping."
---

# Phase 3 — Service Layer Skill

## When to Use
- Adding a new service class or service method
- Modifying `AiCodeReviewService` or the Ollama prompt
- Adding or changing DTOs (`CodeReviewRequest`, `CodeReviewResponse`)
- Implementing session lifecycle transitions (schedule → join → complete)
- Troubleshooting Spring AI / Ollama connectivity

## Service Creation Workflow

### Step 1 — Create the Service
Place in `src/main/java/com/interviewmanager/service/`

```java
@Service
public class MyEntityService {

    private final MyEntityRepository repository;

    public MyEntityService(MyEntityRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MyEntity> findAll() {
        return repository.findAll();
    }

    @Transactional
    public MyEntity save(MyEntity entity) {
        return repository.save(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
```

### Step 2 — AI Service Modification
If modifying `AiCodeReviewService`:
- Follow `spring-ai.instructions.md` — `ChatClient.Builder` injection
- Never log code content
- Update the system prompt for new review criteria
- Test with Ollama running locally before committing

### Step 3 — DTO Pattern
```java
// Request DTO
public class CodeReviewRequest {
    private String code;
    private String problemDescription;
    // explicit getters/setters
}

// Response DTO
public class CodeReviewResponse {
    private String feedback;
    private LocalDateTime timestamp;
    // explicit getters/setters
}
```

### Step 4 — Update CHANGELOG.md

## Session Lifecycle State Machine

```
SCHEDULED ──(canJoin=true)──► IN_PROGRESS ──(completeSession)──► COMPLETED
```

`canJoin` = `scheduledAt` within ±15 minutes of now, OR `status == IN_PROGRESS`

## Reference Files
- [service-layer.instructions.md](../instructions/service-layer.instructions.md)
- [spring-ai.instructions.md](../instructions/spring-ai.instructions.md)

## Checklist
- [ ] Mutating methods annotated `@Transactional`
- [ ] Read methods annotated `@Transactional(readOnly = true)`
- [ ] Constructor injection (not field injection)
- [ ] AI service uses `ChatClient.Builder`
- [ ] No candidate code in logs
- [ ] CHANGELOG.md updated
