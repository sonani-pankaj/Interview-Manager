package com.interviewmanager.dto;

import java.time.LocalDateTime;

public class CodeReviewResponse {

    private String feedback;
    private String model;
    private LocalDateTime timestamp;

    public CodeReviewResponse() {}

    public CodeReviewResponse(String feedback, String model, LocalDateTime timestamp) {
        this.feedback = feedback;
        this.model = model;
        this.timestamp = timestamp;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
