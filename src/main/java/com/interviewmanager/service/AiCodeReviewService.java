package com.interviewmanager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service responsible for AI-driven code review using a local Ollama LLM.
 *
 * Privacy notice: candidate code is treated as PII — never logged.
 * Inject ChatClient.Builder (never bare ChatClient).
 */
@Service
public class AiCodeReviewService {

    private static final Logger log = LoggerFactory.getLogger(AiCodeReviewService.class);

    private final ChatClient chatClient;

    @Value("${spring.ai.ollama.chat.options.model:codellama}")
    private String modelName;

    public AiCodeReviewService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /**
     * Reviews the provided code submission against the problem description.
     *
     * @param code               the interviewee's submitted code (PII — never logged)
     * @param problemDescription the problem statement used for context
     * @return structured AI feedback string, or a graceful fallback if unavailable
     */
    public String reviewCode(String code, String problemDescription) {
        log.info("Initiating AI code review — model: {}", modelName);

        String systemPrompt = """
                You are an expert software engineer conducting a structured code review.
                Your role is to assess the submitted code fairly and professionally.
                
                Evaluate on these dimensions:
                1. **Correctness** — Does the code solve the problem? Are there bugs or logical errors?
                2. **Best Practices** — Follows language conventions, meaningful naming, DRY principle?
                3. **Efficiency** — Time and space complexity appropriate for the problem?
                4. **Edge Cases** — Does the code handle nulls, empty inputs, boundary conditions?
                5. **Readability** — Is the code easy to understand?
                
                Respond with exactly these sections:
                ## Summary
                (2-3 sentence overall assessment)
                
                ## Issues Found
                (Bullet list — or "None identified" if clean)
                
                ## Suggestions
                (Bullet list of improvements — or "Code looks good" if minimal changes needed)
                
                ## Overall Score
                (Score out of 10, e.g., "7/10")
                
                Be concise, constructive, and professional. Do NOT reveal the expected solution.
                """;

        String userPrompt = String.format("""
                **Problem:**
                %s
                
                **Submitted Code:**
                ```
                %s
                ```
                
                Please review this submission.
                """, problemDescription, code);

        try {
            String result = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();
            log.info("AI code review completed successfully — model: {}", modelName);
            return result;
        } catch (Exception e) {
            log.error("AI code review failed — model: {}, error type: {}", modelName, e.getClass().getSimpleName());
            return """
                    ## AI Review Unavailable
                    
                    The AI code review service could not be reached at this time.
                    
                    **Action required:** Please add manual feedback notes below before submitting to the hiring manager.
                    
                    *Ensure Ollama is running and the model is pulled: `ollama pull codellama`*
                    """;
        }
    }
}
