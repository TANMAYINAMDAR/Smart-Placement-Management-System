package com.placement.dto;

import jakarta.validation.constraints.NotBlank;

public class InterviewResultRequest {

    @NotBlank(message = "Result is required")
    private String result; // "SELECTED", "REJECTED", "PENDING"

    private String feedback;

    private boolean updateApplicationStatus = true;

    public InterviewResultRequest() {
    }

    public InterviewResultRequest(String result, String feedback, boolean updateApplicationStatus) {
        this.result = result;
        this.feedback = feedback;
        this.updateApplicationStatus = updateApplicationStatus;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public boolean isUpdateApplicationStatus() {
        return updateApplicationStatus;
    }

    public void setUpdateApplicationStatus(boolean updateApplicationStatus) {
        this.updateApplicationStatus = updateApplicationStatus;
    }
}
