---
name: generate-changelog-entry
description: "Use to generate a structured Keep-a-Changelog 1.0.0 formatted entry for CHANGELOG.md based on the changes made in the current session."
---

# Generate Changelog Entry

## Procedure

1. Review what was changed in this session by examining:
   - New files created
   - Existing files modified
   - Any new features, bug fixes, or refactors

2. Categorise changes into Keep-a-Changelog sections:
   - **Added** — new features, new files, new endpoints
   - **Changed** — changes to existing functionality
   - **Fixed** — bug fixes
   - **Removed** — removed features, deprecated code deleted
   - **Security** — security-related changes

3. Format each entry as:
   ```
   - [Phase N] Short present-tense description of change
   ```

4. Determine the version:
   - If this is the first release: `[0.1.0] - YYYY-MM-DD`
   - For subsequent releases: increment MINOR for features, PATCH for fixes
   - Use `[Unreleased]` if not yet tagged

5. Insert the entry at the top of the `[Unreleased]` section in `CHANGELOG.md`

## Example Output

```markdown
## [0.2.0] - 2026-04-26

### Added
- [Phase 2] Question, QuestionGroup, Interviewer, Interviewee, InterviewSession, Feedback JPA entities
- [Phase 2] SessionStatus and Recommendation enums
- [Phase 2] Repository interfaces for all domain entities
- [Phase 3] AiCodeReviewService with ChatClient.Builder and structured Ollama prompt
- [Phase 3] InterviewSessionService with canJoin validation (±15 min window)
- [Phase 3] FeedbackService with triggerAiReview and submitToManager methods
- [Phase 4] InterviewSessionController with AJAX JSON question navigation endpoints
- [Phase 4] FeedbackController with AI review trigger endpoint
- [Phase 5] 3-column interactive interview view (session/active.html)
- [Phase 5] interview.js with debounced auto-save, hint reveal, and AI review trigger
- [Phase 6] Multi-stage Dockerfile (JDK build / JRE runtime)
- [Phase 6] docker-compose.yml with app + Ollama services

### Changed
- None

### Fixed
- None
```

## Rules
- Use present tense: "Add X", not "Added X" (in the description)
- Be specific: mention file names or feature names
- One entry per logical change, not one per file
- Always update CHANGELOG.md immediately after implementing changes
