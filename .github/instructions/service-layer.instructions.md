---
description: "Use when adding or modifying service layer classes, business logic, or service method signatures. Covers @Transactional rules, DTO mapping, and OWASP input validation."
applyTo: "src/main/java/**/service/**/*.java"
---

# Service Layer Guardrails

## Transaction Rules

1. All **state-mutating** public methods must be annotated `@Transactional`:
   ```java
   @Transactional
   public InterviewSession scheduleSession(InterviewSession session) { ... }
   ```

2. **Read-only** methods should use `@Transactional(readOnly = true)` for performance.

3. Never call repositories directly from controllers — always go through the service layer.

## DTO Mapping Rules

- Write explicit manual mapping in the service — no MapStruct, no ModelMapper
- DTOs go in the `com.interviewmanager.dto` package
- Request DTOs: `<Action>Request` (e.g., `CodeReviewRequest`)
- Response DTOs: `<Subject>Response` (e.g., `CodeReviewResponse`)

## Validation

- Validate all inputs at the service boundary using `jakarta.validation` constraints
- For controller-bound forms, use `@Valid` on method parameters + `BindingResult`
- Throw specific, descriptive exceptions — never swallow exceptions silently

## AI Service Rules

- See `spring-ai.instructions.md` for Spring AI-specific rules
- AI responses must be stored via the `FeedbackService` — never returned directly to the UI without persistence

## Approved Service Methods

### InterviewSessionService
- `scheduleSession(InterviewSession)` — validates no overlap for interviewer, saves
- `joinSession(Long id)` — validates canJoin window (±15 min OR status == IN_PROGRESS), sets IN_PROGRESS
- `submitCode(Long id, String code)` — saves submitted code to session (last write wins)
- `completeSession(Long id)` — sets status to COMPLETED
- `canJoin(InterviewSession)` — returns boolean; pure helper, no DB write
- `getAllOrderedByDate()` — read-only

### FeedbackService
- `createOrUpdate(Feedback)` — saves/updates a feedback record
- `triggerAiReview(Long sessionId)` — calls AiCodeReviewService, persists result to Feedback.aiGeneratedFeedback
- `submitToManager(Long feedbackId)` — sets submittedToManager=true, submittedAt=now()

## Checklist Before Committing a Service Change

- [ ] Mutating methods have `@Transactional`
- [ ] Read-only methods have `@Transactional(readOnly = true)`
- [ ] No repository calls from controllers
- [ ] Input validated at boundary
- [ ] CHANGELOG.md updated
