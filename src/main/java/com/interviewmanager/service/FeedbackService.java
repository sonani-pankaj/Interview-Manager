package com.interviewmanager.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.interviewmanager.domain.Feedback;
import com.interviewmanager.domain.InterviewSession;
import com.interviewmanager.repository.FeedbackRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class FeedbackService {

    private static final Logger log = LoggerFactory.getLogger(FeedbackService.class);

    private final FeedbackRepository feedbackRepository;
    private final InterviewSessionService sessionService;
    private final AiCodeReviewService aiCodeReviewService;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           InterviewSessionService sessionService,
                           AiCodeReviewService aiCodeReviewService) {
        this.feedbackRepository = feedbackRepository;
        this.sessionService = sessionService;
        this.aiCodeReviewService = aiCodeReviewService;
    }

    @Transactional(readOnly = true)
    public Optional<Feedback> findBySessionId(Long sessionId) {
        return feedbackRepository.findBySessionId(sessionId);
    }

    @Transactional(readOnly = true)
    public Feedback findById(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Feedback not found: " + id));
    }

    @Transactional
    public Feedback createOrUpdate(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    /**
     * Triggers AI code review for the session's submitted code.
     * The AI feedback is persisted to the Feedback entity.
     * Candidate code is never logged (PII).
     *
     * @param sessionId the session to review
     * @return the updated Feedback with AI-generated content
     */
    @Transactional
    public Feedback triggerAiReview(Long sessionId) {
        InterviewSession session = sessionService.findById(sessionId);

        String code = session.getSubmittedCode();
        String problemDescription = session.getQuestionGroup() != null
                ? session.getQuestionGroup().getDescription()
                : "General coding assessment";

        if (code == null || code.isBlank()) {
            log.warn("AI review requested for session {} but no code has been submitted", sessionId);
            problemDescription = "No code submitted yet.";
            code = "// No code submitted";
        }

        log.info("Triggering AI code review for session {}", sessionId);
        String aiFeedback = aiCodeReviewService.reviewCode(code, problemDescription);

        Feedback feedback = feedbackRepository.findBySessionId(sessionId)
                .orElse(new Feedback(session));
        feedback.setAiGeneratedFeedback(aiFeedback);

        return feedbackRepository.save(feedback);
    }

    /**
     * Marks feedback as submitted to the hiring manager.
     * Sets submittedToManager=true and records the submission timestamp.
     *
     * @param feedbackId the feedback record to submit
     * @return the updated Feedback
     */
    @Transactional
    public Feedback submitToManager(Long feedbackId) {
        Feedback feedback = findById(feedbackId);
        feedback.setSubmittedToManager(true);
        feedback.setSubmittedAt(LocalDateTime.now());
        return feedbackRepository.save(feedback);
    }
}
