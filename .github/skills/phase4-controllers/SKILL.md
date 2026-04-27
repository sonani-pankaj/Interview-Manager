---
name: phase4-controllers
description: "Use when: adding endpoints, modifying URL routing, adding AJAX JSON responses, or implementing form submission handlers. Covers CSRF requirements, content-type negotiation, @ControllerAdvice error handling, and JSON response format."
---

# Phase 4 — Controller Layer Skill

## When to Use
- Adding a new `@Controller` or `@RestController`
- Adding a new endpoint (GET/POST)
- Adding an AJAX JSON endpoint (returns `ResponseEntity<>`)
- Modifying form submission or redirect logic
- Implementing error handling via `@ControllerAdvice`

## Controller Patterns

### Standard Thymeleaf Controller
```java
@Controller
@RequestMapping("/interviewers")
public class InterviewerController {

    private final InterviewerService service;

    public InterviewerController(InterviewerService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("interviewers", service.findAll());
        return "interviewer/list";  // maps to templates/interviewer/list.html
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Interviewer interviewer,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "interviewer/form";
        }
        service.save(interviewer);
        return "redirect:/interviewers";
    }
}
```

### AJAX JSON Endpoint
```java
@PostMapping(value = "/{id}/code", consumes = MediaType.APPLICATION_JSON_VALUE,
             produces = MediaType.APPLICATION_JSON_VALUE)
@ResponseBody
public ResponseEntity<Map<String, String>> submitCode(
        @PathVariable Long id,
        @RequestBody @Valid CodeSubmitRequest request) {
    sessionService.submitCode(id, request.getCode());
    return ResponseEntity.ok(Map.of("status", "saved"));
}
```

### Error Response Format (AJAX)
Always return consistent JSON on error:
```json
{ "error": "Human-readable message", "code": "SNAKE_CASE_CODE" }
```

## CSRF for Thymeleaf Forms

Thymeleaf handles CSRF automatically via `th:action`. For AJAX calls, the JS must
read the CSRF token from meta tags (see `javascript.instructions.md`).

Add to `layout/base.html`:
```html
<meta name="_csrf" th:content="${_csrf.token}" />
<meta name="_csrf_header" th:content="${_csrf.headerName}" />
```

## Routing Map

| Path | Method | Controller | Response |
|------|--------|-----------|----------|
| `/` | GET | DashboardController | Thymeleaf |
| `/sessions` | GET | InterviewSessionController | Thymeleaf |
| `/sessions/new` | GET | InterviewSessionController | Thymeleaf form |
| `/sessions` | POST | InterviewSessionController | Redirect |
| `/sessions/{id}/join` | GET | InterviewSessionController | Redirect |
| `/sessions/{id}/active` | GET | InterviewSessionController | Thymeleaf |
| `/sessions/{id}/code` | POST | InterviewSessionController | JSON |
| `/sessions/{id}/questions/{index}` | GET | InterviewSessionController | JSON |
| `/sessions/{id}/feedback` | GET | FeedbackController | Thymeleaf |
| `/sessions/{id}/feedback` | POST | FeedbackController | Redirect |
| `/sessions/{id}/ai-review` | POST | FeedbackController | JSON |
| `/feedback/{id}/submit` | POST | FeedbackController | Redirect |
| `/interviewers` | GET/POST | InterviewerController | Thymeleaf |
| `/interviewees` | GET/POST | IntervieweeController | Thymeleaf |
| `/question-groups` | GET/POST | QuestionGroupController | Thymeleaf |

## Checklist
- [ ] All POST handlers protected by CSRF (via `th:action` or AJAX CSRF header)
- [ ] AJAX endpoints return `application/json`
- [ ] No repository calls in controllers
- [ ] Form submissions validate with `@Valid` + `BindingResult`
- [ ] Error responses are JSON with consistent format
- [ ] CHANGELOG.md updated
