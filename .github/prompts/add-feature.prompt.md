---
name: add-feature
description: "Use to add a new feature to the Interview Manager. Guides through research, planning, implementation, and changelog entry. Parameterized by featureName, targetPhase, and description."
---

# Add Feature — Interview Manager

## Parameters
- **featureName**: The name of the feature (e.g., "Question Search", "Export Feedback PDF")
- **targetPhase**: The primary phase affected (phase1 through phase6)
- **description**: A 1-2 sentence description of what the feature should do

## Procedure

### Step 1 — Load Phase Skill
Before writing any code, load the relevant phase skill:
- `/phase1-foundation` for dependency/config changes
- `/phase2-domain` for new entities or repositories
- `/phase3-services` for new service methods or AI changes
- `/phase4-controllers` for new endpoints
- `/phase5-frontend` for templates or JS changes
- `/phase6-docker` for containerisation changes

### Step 2 — Research Existing Code
Search the codebase for:
- Related entities, services, controllers that the new feature touches
- Existing patterns to follow (naming, transaction handling, etc.)
- Potential conflicts with existing routes or domain logic

### Step 3 — Plan
State clearly:
- Which files will be added or modified
- What the data flow is (from UI → controller → service → repository)
- Any new database columns/tables required

### Step 4 — Implement
Follow these rules in order:
1. Domain changes first (entities/repos) following `domain-model.instructions.md`
2. Service layer changes following `service-layer.instructions.md`
3. Controller changes following `phase4-controllers` skill
4. Frontend changes following `thymeleaf.instructions.md` and `javascript.instructions.md`

### Step 5 — Generate Changelog Entry
Use `/generate-changelog-entry` after implementation to add the CHANGELOG.md entry.

### Step 6 — Verify
Run the app and manually verify the feature:
```
mvn spring-boot:run
```
Then navigate to the affected pages and confirm expected behaviour.

## Rules
- Follow all guardrails from `.github/copilot-instructions.md`
- No new dependencies without a CHANGELOG entry and BOM compatibility check
- No breaking changes to existing API routes without a CHANGELOG `Changed` entry
- Every PR/session must end with an updated CHANGELOG.md
