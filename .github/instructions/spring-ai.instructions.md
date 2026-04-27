---
description: "Use when writing or modifying Spring AI service classes, code review prompts, or Ollama integration. Covers ChatClient.Builder injection, PII rules, structured prompt templates, and error handling."
applyTo: "src/main/java/**/*Ai*.java"
---

# Spring AI Guardrails

## Injection Rule

**Always inject `ChatClient.Builder`** — never inject `ChatClient` directly:

```java
// CORRECT
private final ChatClient chatClient;

public AiCodeReviewService(ChatClient.Builder builder) {
    this.chatClient = builder.build();
}

// WRONG — do not do this
@Autowired
private ChatClient chatClient;
```

## PII & Privacy Rules

- **Never log candidate code** — it is treated as sensitive PII
- Never log personal candidate data (name, email, role)
- Log only: invocation start/end timestamps and error types (no payloads)
- Use log level `DEBUG` for trace info, `ERROR` only for exceptions

## Prompt Template Structure

Always use a **system prompt + user prompt** separation:

```java
String systemPrompt = """
    You are an expert software engineer conducting a code review.
    Evaluate the submitted code for: correctness, best practices, efficiency, and edge cases.
    Respond with structured sections: Summary, Issues Found, Suggestions, Overall Score (1-10).
    Be concise and professional. Do not reveal the expected solution.
    """;

String userPrompt = String.format("""
    Problem: %s
    
    Submitted Code:
    ```
    %s
    ```
    """, problemDescription, code);

String result = chatClient.prompt()
    .system(systemPrompt)
    .user(userPrompt)
    .call()
    .content();
```

## Error Handling

Always wrap ChatClient calls in try/catch:

```java
try {
    return chatClient.prompt().system(systemPrompt).user(userPrompt).call().content();
} catch (Exception e) {
    log.error("AI code review failed: {}", e.getMessage());
    return "AI review unavailable at this time. Please add manual feedback.";
}
```

## Model Configuration

- Model is configured via `application.yml` — do not hardcode model names in Java
- The service should work with any Ollama-compatible model (codellama, llama3, mistral)

## Checklist Before Committing an AI Service Change

- [ ] `ChatClient.Builder` injected, not `ChatClient`
- [ ] No candidate code logged
- [ ] System + user prompt separation in place
- [ ] Exception caught and returns graceful fallback string
- [ ] CHANGELOG.md updated
