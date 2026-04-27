# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed
- [Phase 1] H2 datasource switched from in-memory (`jdbc:h2:mem:interviewdb`) to file-based (`jdbc:h2:file:./data/interviewdb`) so data persists across application restarts; `data/.gitkeep` added to track the directory; H2 data files gitignored

### Fixed
- [Phase 5] Renamed Thymeleaf model attribute `session` to `interviewSession` in session/feedback controllers and templates to avoid collision with Thymeleaf built-in HTTP session variable (was causing `/sessions/{id}` to show `Not assigned` / `UNKNOWN` despite valid data)
- [Phase 4] `DashboardController` — now loads sessions once per request and reuses the same list for `sessions` and `totalCount`
- [Phase 3] `InterviewSessionService.findAllOrderedByDate()` — now uses eager-fetch query to avoid lazy-loading failures in Thymeleaf views when `open-in-view=false`
- [Phase 2] `InterviewSessionRepository` — added `findAllWithDetailsOrderedByDateDesc()` with `LEFT JOIN FETCH` for interviewer/interviewee/questionGroup to keep dashboard and session list rendering stable for incomplete legacy rows
- [Phase 5] `dashboard/index.html` — made recent sessions table null-safe for legacy/incomplete records to prevent 500 errors on `/`
- [Phase 5] `session/view.html` — made session detail rendering null-safe for legacy/incomplete records (`interviewer`, `interviewee`, `questionGroup`, `scheduledAt`, `status`) to prevent 500 errors on `/sessions/{id}`
- [Phase 3] `InterviewSessionService.canJoin()` — now returns `false` when `status` or `scheduledAt` is null instead of throwing runtime exceptions
- [Phase 5] `session/view.html` — fixed Thymeleaf parse error on heading text by replacing invalid concatenation syntax with literal substitution (`|...|`) so `/sessions/{id}` renders correctly
- [Phase 4] `InterviewSessionRepository` — added `findByIdWithDetails()` with `JOIN FETCH` for `interviewer`, `interviewee`, and `questionGroup` to prevent `LazyInitializationException` when `open-in-view=false`
- [Phase 4] `InterviewSessionService` — added `findByIdWithDetails()` service method using the eager-fetch repository query
- [Phase 4] `InterviewSessionController` — `view()` handler now calls `findByIdWithDetails()` so the session detail page renders correctly after session creation

### Added
- [Phase 3] `QuestionService` — CRUD for individual `Question` entities (findByGroupId, findById, save, delete)
- [Phase 4] `QuestionController` — nested CRUD endpoints at `/question-groups/{groupId}/questions`, handles hints as newline-delimited textarea → `List<String>` mapping
- [Phase 4] `TopQuestionController` — top-level CRUD at `/questions`; GET list, GET new/edit form, POST save, POST delete; group assigned via dropdown `groupId` param
- [Phase 5] `question/list.html` — lists questions within a group with solution/hint indicators and delete confirmation
- [Phase 5] `question/form.html` — create/edit question form with title, problem description, expected solution, and per-line hints textarea
- [Phase 5] `question/all.html` — top-level questions list showing group badge, solution badge, hints count, and edit/delete actions

### Changed
- [Phase 3] `InterviewerService` — added `findByIdWithGroups()` and `findAllWithGroups()` to eagerly initialise the lazy `assignedGroups` collection within the transaction
- [Phase 4] `InterviewerController` — now injects `QuestionGroupService`; `save()` accepts `assignedGroupIds` request param and resolves entities before persisting; `list()` uses `findAllWithGroups()`; `newForm()`/`editForm()` pass `allGroups` and `assignedGroupIds` to the model
- [Phase 5] `questiongroup/list.html` — added "Questions" button linking to `/question-groups/{id}/questions`
- [Phase 5] `interviewer/form.html` — added question group checkboxes section for pre-assigning groups to an interviewer
- [Phase 5] `interviewer/list.html` — added "Groups" column showing assigned group count badge
- [Phase 5] `layout/base.html` — added "Questions" nav item linking to `/questions`
- [Phase 5] `dashboard/index.html` — added "+ Add Question" button next to "+ Schedule Session"

### Fixed
- [Phase 2] Replaced `#httpServletRequest.requestURI` (removed in Thymeleaf 3.1) in `layout/base.html` with a `currentUri` model attribute injected by new `GlobalModelAdvice` `@ControllerAdvice`
- [Phase 5] `QuestionGroupService.findAll()` / `findById()` — initialise lazy `questions` collection within `@Transactional` to prevent `LazyInitializationException` on question-groups list
- [Phase 5] `QuestionService.findAll()` / `findById()` — touch lazy `questionGroup` association within `@Transactional` to prevent `LazyInitializationException` on questions list
- [Phase 5] `GlobalExceptionHandler` — added explicit handler for `NoResourceFoundException` to return a clean 404 instead of being swallowed by the `Exception` catch-all and logged as an unexpected error (was causing `favicon.ico` requests to appear as ERROR in logs)

## [0.2.1] - 2026-04-26

### Changed
- [Phase 1] Migrated build tool from Maven to Gradle (Groovy DSL, Gradle 9.4.0)
- [Phase 1] Replaced `pom.xml` with `build.gradle` and `settings.gradle`; generated Gradle wrapper via `gradle wrapper --gradle-version 9.4.0`
- [Phase 6] Updated `Dockerfile` — Stage 1 now uses Gradle wrapper (`./gradlew bootJar`) instead of Maven
- [Phase 6] Updated `.dockerignore` — excludes `build/` and `.gradle/` instead of `target/` and `.mvn/`

## [0.2.0] - 2026-04-27

### Added
- [Phase 2] `Feedback.java` entity with @OneToOne to InterviewSession, Recommendation enum, submittedToManager flag
- [Phase 2] `QuestionRepository`, `QuestionGroupRepository`, `InterviewerRepository`, `IntervieweeRepository`, `InterviewSessionRepository`, `FeedbackRepository` — all Spring Data JPA interfaces
- [Phase 3] `AiCodeReviewService` — ChatClient.Builder injection, system+user prompt separation, PII-safe (no code logging), graceful fallback
- [Phase 3] `QuestionGroupService`, `InterviewerService`, `IntervieweeService` — CRUD with @Transactional
- [Phase 3] `InterviewSessionService` — ±15-minute join window, canJoin(), submitCode(), completeSession()
- [Phase 3] `FeedbackService` — createOrUpdate, triggerAiReview, submitToManager
- [Phase 3] `CodeReviewRequest`, `CodeReviewResponse` DTOs
- [Phase 4] `SecurityConfig` — Spring Security filter chain, H2 console exempt, login/logout configured
- [Phase 4] `GlobalExceptionHandler` — @ControllerAdvice, no stack traces exposed, JSON/HTML adaptive responses
- [Phase 4] `DashboardController`, `InterviewSessionController`, `FeedbackController`, `InterviewerController`, `IntervieweeController`, `QuestionGroupController`, `LoginController`
- [Phase 5] `layout/base.html` — Bootstrap 5 CDN, CSRF meta tags, navbar, flash message handling
- [Phase 5] `login.html`, `dashboard/index.html` — authentication and stats dashboard
- [Phase 5] `session/list.html`, `session/form.html`, `session/view.html`, `session/active.html` — full session lifecycle UI
- [Phase 5] `feedback/form.html` — manual notes + AI review display + submit-to-manager action
- [Phase 5] `interviewer/list.html`, `interviewer/form.html`, `interviewee/list.html`, `interviewee/form.html`, `questiongroup/list.html`, `questiongroup/form.html` — CRUD templates
- [Phase 5] `error/not-found.html`, `error/general.html` — user-safe error pages
- [Phase 5] `static/css/app.css` — global styles
- [Phase 5] `static/css/interview.css` — 3-column grid layout for active interview
- [Phase 5] `static/js/interview.js` — loadQuestion(), toggleSolution(), revealNextHint(), autoSaveCode (2s debounce), navigatePrev/Next(), triggerAiReview() with Bootstrap modal
- [Phase 6] `Dockerfile` — multi-stage eclipse-temurin:21-jdk-alpine (build) → eclipse-temurin:21-jre-alpine (runtime), non-root user
- [Phase 6] `docker-compose.yml` — app + ollama services, named volume, bridge network
- [Phase 6] `.dockerignore` — excludes target/, .git/, .github/, *.md

## [0.1.0] - 2026-04-26

### Added
- [Phase 0] `.github/copilot-instructions.md` — project-wide always-on AI coding rules with pinned tech stack versions
- [Phase 0] `domain-model.instructions.md` — guardrails for JPA entities (TEXT columns, @ElementCollection, no Lombok)
- [Phase 0] `service-layer.instructions.md` — guardrails for @Transactional rules and DTO mapping
- [Phase 0] `spring-ai.instructions.md` — guardrails for ChatClient.Builder injection and PII protection
- [Phase 0] `thymeleaf.instructions.md` — guardrails for layout:decorate, CSRF, and no inline scripts
- [Phase 0] `javascript.instructions.md` — guardrails for fetch() API, debounce, no eval(), no external libraries
- [Phase 0] `jpa-migration.instructions.md` — guardrails for dialect-agnostic H2/MS SQL configuration
- [Phase 0] `phase1-foundation` skill — workflow for dependency and config changes
- [Phase 0] `phase2-domain` skill — workflow for entity and repository changes
- [Phase 0] `phase3-services` skill — workflow for service layer and AI integration changes
- [Phase 0] `phase4-controllers` skill — workflow for endpoint and routing changes
- [Phase 0] `phase5-frontend` skill — workflow for Thymeleaf templates and JS changes
- [Phase 0] `phase6-docker` skill — workflow for containerisation changes
- [Phase 0] `add-feature.prompt.md` — parameterised prompt for AI-driven feature additions
- [Phase 0] `generate-changelog-entry.prompt.md` — prompt for generating changelog entries
- [Phase 1] `pom.xml` — Spring Boot 3.5.14, Spring AI BOM 1.0.0, H2, Thymeleaf Layout Dialect 4.0.1
- [Phase 1] `application.yml` — H2 in-memory config active; MS SQL Server block commented; Ollama config
- [Phase 1] `InterviewManagerApplication.java` — Spring Boot entry point
- [Phase 1] `InterviewManagerApplicationTests.java` — context loads smoke test
- [Phase 2] `Question`, `QuestionGroup`, `Interviewer`, `Interviewee`, `InterviewSession`, `Feedback` JPA entities
- [Phase 2] `SessionStatus` and `Recommendation` domain enums
- [Phase 2] `QuestionRepository`, `QuestionGroupRepository`, `InterviewerRepository`, `IntervieweeRepository`, `InterviewSessionRepository`, `FeedbackRepository` — JPA repository interfaces
- [Phase 3] `AiCodeReviewService` — Spring AI ChatClient.Builder with structured Ollama prompt for code review
- [Phase 3] `InterviewSessionService` — session lifecycle management with ±15-min canJoin validation
- [Phase 3] `FeedbackService` — feedback CRUD, AI review trigger, submit-to-manager workflow
- [Phase 3] `QuestionGroupService`, `InterviewerService`, `IntervieweeService` — CRUD service wrappers
- [Phase 3] `CodeReviewRequest`, `CodeReviewResponse` DTOs
- [Phase 4] `DashboardController` — history dashboard with aggregate stats
- [Phase 4] `InterviewSessionController` — CRUD + AJAX JSON question navigation + code submit endpoints
- [Phase 4] `FeedbackController` — feedback CRUD + AI review AJAX endpoint + submit-to-manager
- [Phase 4] `InterviewerController`, `IntervieweeController`, `QuestionGroupController` — full CRUD controllers
- [Phase 4] `GlobalExceptionHandler` — @ControllerAdvice for user-safe error pages
- [Phase 5] `layout/base.html` — Bootstrap 5 CDN base layout with navbar and CSRF meta tags
- [Phase 5] `dashboard/index.html` — session history table with status badges and stat cards
- [Phase 5] `session/list.html` — paginated session list with time-aware Join button
- [Phase 5] `session/schedule.html` — new session scheduling form
- [Phase 5] `session/active.html` — 3-column interactive interview view (problem / code / hints)
- [Phase 5] `session/feedback.html` — feedback form with AI review integration panel
- [Phase 5] `interviewer/`, `interviewee/`, `question-group/` list and form templates
- [Phase 5] `static/css/style.css` — CSS Grid 3-column layout, hint reveal animations, status badges
- [Phase 5] `static/js/interview.js` — question navigation, solution toggle, hint reveal, debounced auto-save, AI review trigger
- [Phase 6] `Dockerfile` — multi-stage build (eclipse-temurin:21-jdk-alpine → eclipse-temurin:21-jre-alpine)
- [Phase 6] `docker-compose.yml` — app + Ollama services with persistent volume
- [Phase 6] `.dockerignore` — excludes target/, .git/, .github/
