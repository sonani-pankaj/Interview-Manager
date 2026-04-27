---
description: "Use when writing or modifying vanilla JavaScript files for the Interview Manager. Covers fetch() API rules, error handling, debounce requirements, no external libraries, and no eval()."
applyTo: "src/main/resources/static/**/*.js"
---

# JavaScript Guardrails

## No External Libraries

- No jQuery, no React, no Vue, no Alpine, no Axios
- Use the browser-native `fetch()` API for all HTTP calls
- Use the browser-native DOM API for all UI manipulation

## Fetch API Rules

Every `fetch()` call must:
1. Include a `.catch()` error handler
2. Check `response.ok` before parsing JSON
3. Show a user-visible error message on failure

```javascript
// CORRECT
fetch(`/sessions/${sessionId}/questions/${index}`)
    .then(response => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return response.json();
    })
    .then(data => {
        updateUI(data);
    })
    .catch(err => {
        console.error('Failed to load question:', err);
        showError('Failed to load question. Please refresh.');
    });

// WRONG — no .catch(), no response.ok check
fetch('/sessions/1/questions/0').then(r => r.json()).then(d => updateUI(d));
```

## POST Requests with CSRF

For POST requests via fetch, read the CSRF token from the meta tag:

```javascript
function getCsrfToken() {
    const meta = document.querySelector('meta[name="_csrf"]');
    const header = document.querySelector('meta[name="_csrf_header"]');
    return { token: meta?.content, header: header?.content };
}

function postJson(url, body) {
    const csrf = getCsrfToken();
    const headers = { 'Content-Type': 'application/json' };
    if (csrf.header) headers[csrf.header] = csrf.token;
    return fetch(url, { method: 'POST', headers, body: JSON.stringify(body) });
}
```

## Debounce Rule

Any function that triggers a server call on user input (e.g., auto-save) **must** be debounced with a minimum delay of 2000ms:

```javascript
function debounce(fn, delay) {
    let timer;
    return function(...args) {
        clearTimeout(timer);
        timer = setTimeout(() => fn.apply(this, args), delay);
    };
}

const autoSaveCode = debounce(function() {
    // fetch POST to save code
}, 2000);

document.getElementById('candidate-code').addEventListener('input', autoSaveCode);
```

## Security Rules

- **No `eval()`** — never under any circumstance
- **No `innerHTML` with unsanitized server data** — use `textContent` or create DOM nodes programmatically
- **No inline event handlers** (`onclick="..."`) — always `addEventListener`

## Module Structure (interview.js)

The interview.js file must export/expose these functions:
- `loadQuestion(index)` — fetches question data and updates all 3 columns
- `toggleSolution()` — shows/hides the solution panel
- `revealNextHint()` — reveals the next hidden hint
- `autoSaveCode()` — debounced code save (internal, bound to input event)
- `navigatePrev()` / `navigateNext()` — moves to adjacent question
- `triggerAiReview()` — POSTs to AI review endpoint, shows spinner, injects result

## Checklist Before Committing a JS Change

- [ ] No external library imports
- [ ] Every `fetch()` has `.catch()` and `response.ok` check
- [ ] Auto-save functions debounced ≥ 2000ms
- [ ] No `eval()`
- [ ] No `innerHTML` with unsanitized data
- [ ] No inline event handlers
- [ ] CHANGELOG.md updated
