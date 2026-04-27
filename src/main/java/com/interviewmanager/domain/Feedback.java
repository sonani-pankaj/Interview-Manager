package com.interviewmanager.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    private InterviewSession session;

    @Column(name = "manual_notes", columnDefinition = "TEXT")
    private String manualNotes;

    @Column(name = "ai_generated_feedback", columnDefinition = "TEXT")
    private String aiGeneratedFeedback;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Recommendation recommendation;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "submitted_to_manager", nullable = false)
    private boolean submittedToManager = false;

    // --- Constructors ---

    public Feedback() {}

    public Feedback(InterviewSession session) {
        this.session = session;
    }

    // --- Getters & Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InterviewSession getSession() {
        return session;
    }

    public void setSession(InterviewSession session) {
        this.session = session;
    }

    public String getManualNotes() {
        return manualNotes;
    }

    public void setManualNotes(String manualNotes) {
        this.manualNotes = manualNotes;
    }

    public String getAiGeneratedFeedback() {
        return aiGeneratedFeedback;
    }

    public void setAiGeneratedFeedback(String aiGeneratedFeedback) {
        this.aiGeneratedFeedback = aiGeneratedFeedback;
    }

    public Recommendation getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(Recommendation recommendation) {
        this.recommendation = recommendation;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public boolean isSubmittedToManager() {
        return submittedToManager;
    }

    public void setSubmittedToManager(boolean submittedToManager) {
        this.submittedToManager = submittedToManager;
    }
}
