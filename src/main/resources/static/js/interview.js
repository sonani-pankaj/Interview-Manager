/**
 * interview.js — Active Interview Session controller
 *
 * Rules enforced:
 * - No external libraries; vanilla JS only
 * - All fetch() calls include .catch() error handler and response.ok check
 * - Auto-save debounced at 2000ms minimum
 * - No eval(), no innerHTML with unsanitized data
 * - CSRF token read from <meta name="_csrf"> and <meta name="_csrf_header">
 */

(function () {
    'use strict';

    // ── Bootstrap data from server-rendered JSON block ──────────────────────
    var sessionData = JSON.parse(document.getElementById('session-data').textContent);
    var SESSION_ID = sessionData.sessionId;
    var QUESTION_COUNT = sessionData.questionCount;
    var currentIndex = sessionData.currentIndex || 0;

    // ── CSRF helpers ─────────────────────────────────────────────────────────
    function getCsrfToken() {
        return document.querySelector('meta[name="_csrf"]').getAttribute('content');
    }
    function getCsrfHeader() {
        return document.querySelector('meta[name="_csrf_header"]').getAttribute('content');
    }

    // ── DOM references ────────────────────────────────────────────────────────
    var elQIndex       = document.getElementById('q-index');
    var elQTotal       = document.getElementById('q-total');
    var elTitle        = document.getElementById('question-title');
    var elProblem      = document.getElementById('problem-description');
    var elBtnPrev      = document.getElementById('btn-prev');
    var elBtnNext      = document.getElementById('btn-next');
    var elCodeEditor   = document.getElementById('code-editor');
    var elSolutionPanel = document.getElementById('solution-panel');
    var elSolutionBtn  = document.getElementById('btn-solution');
    var elSolutionContent = document.getElementById('solution-content');
    var elHintsContainer = document.getElementById('hints-container');
    var elHintCounter  = document.getElementById('hint-counter');
    var elNoHintsMsg   = document.getElementById('no-hints-msg');
    var elSaveStatus   = document.getElementById('save-status');
    var elBtnRevealHint = document.getElementById('btn-reveal-hint');

    // Per-question state: hints revealed count and question data cache
    var questionCache = {};
    var currentHintIndex = -1;
    var currentQuestion = null;
    var solutionVisible = false;

    // ── Initialise ────────────────────────────────────────────────────────────
    if (QUESTION_COUNT > 0) {
        loadQuestion(currentIndex);
    }

    // ── Auto-save (debounced 2000ms) ─────────────────────────────────────────
    var autoSaveTimer = null;

    if (elCodeEditor) {
        elCodeEditor.addEventListener('input', function () {
            setSaveStatus('Unsaved changes…');
            clearTimeout(autoSaveTimer);
            autoSaveTimer = setTimeout(autoSaveCode, 2000);
        });
    }

    function autoSaveCode() {
        var code = elCodeEditor ? elCodeEditor.value : '';
        setSaveStatus('Saving…');

        fetch('/sessions/' + SESSION_ID + '/code', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json',
                [getCsrfHeader()]: getCsrfToken()
            },
            body: JSON.stringify({ code: code })
        })
        .then(function (response) {
            if (!response.ok) { throw new Error('Save failed: ' + response.status); }
            return response.json();
        })
        .then(function () {
            setSaveStatus('Saved ✓');
            setTimeout(function () { setSaveStatus(''); }, 3000);
        })
        .catch(function (err) {
            setSaveStatus('Save failed — check connection');
            console.error('Auto-save error:', err.message);
        });
    }

    function setSaveStatus(msg) {
        if (elSaveStatus) { elSaveStatus.textContent = msg; }
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    window.navigatePrev = function () {
        if (currentIndex > 0) {
            loadQuestion(currentIndex - 1);
        }
    };

    window.navigateNext = function () {
        if (currentIndex < QUESTION_COUNT - 1) {
            loadQuestion(currentIndex + 1);
        }
    };

    /**
     * Fetches question data from server and updates the problem panel.
     * Uses a local cache to avoid redundant network calls.
     *
     * @param {number} index - zero-based question index
     */
    window.loadQuestion = function (index) {
        if (questionCache[index]) {
            renderQuestion(index, questionCache[index]);
            return;
        }

        fetch('/sessions/' + SESSION_ID + '/questions/' + index, {
            headers: { 'Accept': 'application/json' }
        })
        .then(function (response) {
            if (!response.ok) { throw new Error('Failed to load question: ' + response.status); }
            return response.json();
        })
        .then(function (data) {
            questionCache[index] = data;
            renderQuestion(index, data);
        })
        .catch(function (err) {
            console.error('loadQuestion error:', err.message);
            if (elProblem) { elProblem.textContent = 'Failed to load question. Please refresh.'; }
        });
    };

    function renderQuestion(index, data) {
        currentIndex = index;
        currentQuestion = data;
        currentHintIndex = -1;
        solutionVisible = false;

        // Update problem panel
        if (elQIndex)  { elQIndex.textContent = index + 1; }
        if (elQTotal)  { elQTotal.textContent = data.total; }
        if (elTitle)   { elTitle.textContent = data.title; }
        if (elProblem) { elProblem.textContent = data.problemDescription; }

        // Reset hints
        if (elHintsContainer) { elHintsContainer.innerHTML = ''; }
        updateHintUI();

        // Reset solution panel
        if (elSolutionPanel) { elSolutionPanel.classList.add('d-none'); }
        if (elSolutionBtn)   { elSolutionBtn.textContent = 'Show Solution'; }
        if (elSolutionContent) { elSolutionContent.textContent = ''; }

        // Update navigation buttons
        if (elBtnPrev) { elBtnPrev.disabled = index === 0; }
        if (elBtnNext) { elBtnNext.disabled = index >= QUESTION_COUNT - 1; }

        // Hide solution button if no solution exists
        if (elSolutionBtn) {
            elSolutionBtn.style.display = data.hasSolution ? '' : 'none';
        }
    }

    // ── Solution toggle ───────────────────────────────────────────────────────
    window.toggleSolution = function () {
        if (!currentQuestion || !elSolutionPanel) { return; }
        solutionVisible = !solutionVisible;
        if (solutionVisible) {
            // Solution text is NOT loaded here for security — it's loaded via a separate
            // privileged endpoint (future enhancement). Currently shows a placeholder.
            elSolutionContent.textContent = '// Solution content will be loaded in a future phase.';
            elSolutionPanel.classList.remove('d-none');
            elSolutionBtn.textContent = 'Hide Solution';
        } else {
            elSolutionPanel.classList.add('d-none');
            elSolutionBtn.textContent = 'Show Solution';
        }
    };

    // ── Hints ─────────────────────────────────────────────────────────────────
    window.revealNextHint = function () {
        if (!currentQuestion) { return; }
        var hints = currentQuestion.hints || [];
        currentHintIndex++;

        if (currentHintIndex >= hints.length) {
            currentHintIndex = hints.length; // cap
            updateHintUI();
            return;
        }

        var hintEl = document.createElement('div');
        hintEl.className = 'hint-item';
        // Use textContent (not innerHTML) to prevent XSS
        hintEl.textContent = (currentHintIndex + 1) + '. ' + hints[currentHintIndex];
        if (elHintsContainer) { elHintsContainer.appendChild(hintEl); }
        updateHintUI();
    };

    function updateHintUI() {
        var hints = currentQuestion ? (currentQuestion.hints || []) : [];
        var revealed = Math.max(0, currentHintIndex + 1);

        if (elHintCounter) {
            elHintCounter.textContent = revealed + ' of ' + hints.length + ' revealed';
        }
        if (elNoHintsMsg) {
            elNoHintsMsg.style.display = hints.length === 0 ? '' : 'none';
        }
        if (elBtnRevealHint) {
            elBtnRevealHint.disabled = hints.length === 0 || currentHintIndex >= hints.length - 1;
        }
    }

    // ── AI Review ─────────────────────────────────────────────────────────────
    window.triggerAiReview = function () {
        var modal = new bootstrap.Modal(document.getElementById('aiModal'));
        var loadingEl = document.getElementById('ai-review-loading');
        var contentEl = document.getElementById('ai-review-content');

        loadingEl.classList.remove('d-none');
        contentEl.classList.add('d-none');
        contentEl.textContent = '';
        modal.show();

        fetch('/sessions/' + SESSION_ID + '/ai-review', {
            method: 'POST',
            headers: {
                'Accept': 'application/json',
                [getCsrfHeader()]: getCsrfToken()
            }
        })
        .then(function (response) {
            if (!response.ok) { throw new Error('AI review failed: ' + response.status); }
            return response.json();
        })
        .then(function (data) {
            loadingEl.classList.add('d-none');
            contentEl.classList.remove('d-none');
            // Use textContent (not innerHTML) — feedback is plain text / markdown
            contentEl.textContent = data.aiGeneratedFeedback || 'No feedback returned.';
        })
        .catch(function (err) {
            loadingEl.classList.add('d-none');
            contentEl.classList.remove('d-none');
            contentEl.textContent = 'AI review could not be completed. Ensure Ollama is running.';
            console.error('AI review error:', err.message);
        });
    };

}());
