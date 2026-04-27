---
name: phase5-frontend
description: "Use when: modifying Thymeleaf HTML templates, static CSS, or the interview.js vanilla JavaScript. Covers layout:decorate requirement, AJAX error handling, 3-column active view layout, accessibility, and session-data JSON pattern."
---

# Phase 5 — Frontend Skill

## When to Use
- Creating or modifying a Thymeleaf template
- Modifying `style.css` (layout, interview columns, status badges)
- Modifying `interview.js` (question navigation, hint reveal, auto-save, AI review trigger)
- Adding new interactive behaviour to any template
- Troubleshooting the 3-column active interview view

## 3-Column Interview View Architecture

```
┌─────────────────┬──────────────────────────────┬──────────────────┐
│  LEFT (30%)     │  MIDDLE (40%)                │  RIGHT (30%)     │
│                 │                              │                  │
│  Problem        │  Expected Solution           │  Hints           │
│  Description    │  (hidden/toggleable)         │  (one-by-one)    │
│                 │                              │                  │
│  Question       │  Candidate Code Textarea     │  Reveal Next     │
│  counter        │  (auto-save debounced 2s)    │  Hint button     │
│  Q N / Total    │                              │                  │
├─────────────────┴──────────────────────────────┴──────────────────┤
│           ← Prev   |   Q N / Total   |   Next →                   │
└────────────────────────────────────────────────────────────────────┘
```

### Data Bootstrap Pattern (session-data JSON)

Pass server-side data to JavaScript via a single hidden script tag (only allowed inline script):

```html
<script id="session-data" type="application/json" th:inline="javascript">
/*[[${sessionDataJson}]]*/
</script>
```

In JS:
```javascript
const sessionData = JSON.parse(document.getElementById('session-data').textContent);
```

### CSS Grid Layout (style.css)
```css
.interview-grid {
    display: grid;
    grid-template-columns: 30% 40% 30%;
    min-height: calc(100vh - 120px);
    gap: 0;
}
```

## interview.js Function Contracts

| Function | Trigger | Effect |
|----------|---------|--------|
| `loadQuestion(index)` | Nav buttons, init | Fetches `/sessions/{id}/questions/{index}`, updates all 3 columns |
| `toggleSolution()` | "Show/Hide Solution" btn | Toggles `display` of `#solution-panel` |
| `revealNextHint()` | "Reveal Next Hint" btn | Shows next `.hint.hidden` element, updates counter |
| `autoSaveCode` (debounced) | `#candidate-code` input | POST to `/sessions/{id}/code` after 2s idle |
| `navigatePrev()` | "← Prev" btn | Calls `loadQuestion(currentIndex - 1)` |
| `navigateNext()` | "Next →" btn | Calls `loadQuestion(currentIndex + 1)` |
| `triggerAiReview()` | "Generate AI Review" btn | POST to `/sessions/{id}/ai-review`, shows spinner, injects result |

## Template List

| Template | Extends | Purpose |
|----------|---------|---------|
| `layout/base.html` | — | Bootstrap 5 CDN, navbar, CSRF meta tags |
| `dashboard/index.html` | base | Session history table + stat cards |
| `session/list.html` | base | All sessions; "Join" button enabled/disabled by JS |
| `session/schedule.html` | base | New session form |
| `session/active.html` | base | 3-column interview view |
| `session/feedback.html` | base | Feedback form + AI review panel |
| `interviewer/list.html` | base | CRUD table |
| `interviewer/form.html` | base | Create/edit form |
| `interviewee/list.html` | base | CRUD table |
| `interviewee/form.html` | base | Create/edit form |
| `question-group/list.html` | base | CRUD table with question count |
| `question-group/form.html` | base | Group form + inline question management |

## Checklist
- [ ] Template extends `layout/base.html` via `layout:decorate`
- [ ] All forms use `th:action`
- [ ] No inline `<script>` except session-data JSON block
- [ ] All `<input>` have accessible labels
- [ ] JS: every `fetch()` has `.catch()` and `response.ok` check
- [ ] JS: auto-save debounced ≥ 2000ms
- [ ] CHANGELOG.md updated
