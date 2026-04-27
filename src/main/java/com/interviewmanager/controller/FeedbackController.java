package com.interviewmanager.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.interviewmanager.domain.Feedback;
import com.interviewmanager.domain.InterviewSession;
import com.interviewmanager.domain.Recommendation;
import com.interviewmanager.service.FeedbackService;
import com.interviewmanager.service.InterviewSessionService;

@Controller
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final InterviewSessionService sessionService;

    public FeedbackController(FeedbackService feedbackService,
                              InterviewSessionService sessionService) {
        this.feedbackService = feedbackService;
        this.sessionService = sessionService;
    }

    @GetMapping("/sessions/{id}/feedback")
    public String feedbackForm(@PathVariable Long id, Model model) {
        InterviewSession session = sessionService.findById(id);
        Feedback feedback = feedbackService.findBySessionId(id)
                .orElse(new Feedback(session));
        model.addAttribute("interviewSession", session);
        model.addAttribute("feedback", feedback);
        model.addAttribute("recommendations", Recommendation.values());
        return "feedback/form";
    }

    @PostMapping("/sessions/{id}/feedback")
    public String saveFeedback(@PathVariable Long id,
                               @RequestParam(required = false) String manualNotes,
                               @RequestParam(required = false) Recommendation recommendation,
                               RedirectAttributes ra) {
        InterviewSession session = sessionService.findById(id);
        Feedback feedback = feedbackService.findBySessionId(id)
                .orElse(new Feedback(session));
        feedback.setManualNotes(manualNotes);
        feedback.setRecommendation(recommendation);
        feedbackService.createOrUpdate(feedback);
        ra.addFlashAttribute("success", "Feedback saved successfully.");
        return "redirect:/sessions/" + id + "/feedback";
    }

    /**
     * AJAX endpoint — triggers AI code review and returns AI-generated feedback JSON.
     */
    @PostMapping(value = "/sessions/{id}/ai-review", produces = "application/json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> triggerAiReview(@PathVariable Long id) {
        Feedback feedback = feedbackService.triggerAiReview(id);
        return ResponseEntity.ok(Map.of(
                "feedbackId", feedback.getId(),
                "aiGeneratedFeedback", feedback.getAiGeneratedFeedback() != null
                        ? feedback.getAiGeneratedFeedback() : ""
        ));
    }

    @PostMapping("/feedback/{id}/submit")
    public String submitToManager(@PathVariable Long id, RedirectAttributes ra) {
        Feedback feedback = feedbackService.submitToManager(id);
        Long sessionId = feedback.getSession().getId();
        ra.addFlashAttribute("success", "Feedback submitted to hiring manager.");
        return "redirect:/sessions/" + sessionId + "/feedback";
    }
}
