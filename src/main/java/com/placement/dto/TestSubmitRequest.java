package com.placement.dto;

import jakarta.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

public class TestSubmitRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private Long applicationId; // optional

    // Map of QuestionId -> SelectedOption ("A", "B", "C", "D")
    private Map<Long, String> answers = new HashMap<>();

    public TestSubmitRequest() {
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Map<Long, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }
}
