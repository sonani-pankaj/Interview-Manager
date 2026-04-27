package com.interviewmanager.dto;

public class CodeReviewRequest {

    private String code;
    private String problemDescription;

    public CodeReviewRequest() {}

    public CodeReviewRequest(String code, String problemDescription) {
        this.code = code;
        this.problemDescription = problemDescription;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }
}
