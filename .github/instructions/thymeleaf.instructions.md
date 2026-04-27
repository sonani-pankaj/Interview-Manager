---
description: "Use when creating or modifying Thymeleaf HTML templates. Covers layout:decorate requirement, CSRF tokens on forms, th: attribute usage, and the session-data JSON pattern."
applyTo: "src/main/resources/templates/**/*.html"
---

# Thymeleaf Template Guardrails

## Layout Rule

Every template **must** extend `layout/base.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout"
      layout:decorate="~{layout/base}">
<head>
    <title layout:title-pattern="$CONTENT_TITLE - Interview Manager">Page Title</title>
</head>
<body>
<div layout:fragment="content">
    <!-- page content here -->
</div>
</body>
</html>
```

## CSRF Rule

All `<form>` elements must use `th:action` (Thymeleaf automatically injects the CSRF token):

```html
<!-- CORRECT — CSRF included automatically -->
<form th:action="@{/sessions}" method="post">

<!-- WRONG — bypasses CSRF -->
<form action="/sessions" method="post">
```

## Attribute Rules

- Use `th:` prefix attributes — never mix Thymeleaf inline expressions `${...}` directly in HTML attributes without `th:`
- Use `th:text` for text content, `th:value` for input values, `th:href` for links
- Use `th:each` for iteration, `th:if`/`th:unless` for conditionals

```html
<!-- CORRECT -->
<span th:text="${session.status}">status</span>
<a th:href="@{/sessions/{id}/active(id=${session.id})}">Join</a>

<!-- WRONG -->
<span>${session.status}</span>
```

## Inline Script Rule

**No inline `<script>` tags** in templates except the session-data JSON block:

```html
<!-- ONLY allowed inline script — for passing server data to JS -->
<script id="session-data" type="application/json" th:inline="javascript">
    /*[[${sessionDataJson}]]*/
</script>
```

All other JavaScript must be in external files under `static/js/`.

## Form Validation Display

Show validation errors using:

```html
<div th:if="${#fields.hasErrors('fieldName')}" class="invalid-feedback d-block"
     th:errors="*{fieldName}">Error message</div>
```

## Checklist Before Committing a Template Change

- [ ] Template extends `layout/base.html` via `layout:decorate`
- [ ] All forms use `th:action` (not plain `action`)
- [ ] No raw Thymeleaf expressions in HTML attributes (use `th:` prefix)
- [ ] No inline `<script>` except session-data JSON block
- [ ] Accessibility: all `<input>` have `<label>` or `aria-label`
- [ ] CHANGELOG.md updated
