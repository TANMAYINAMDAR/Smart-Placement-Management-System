package com.placement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_attempts")
public class TestAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "test_id", nullable = false)
    private TestAssessment testAssessment;

    @ManyToOne
    @JoinColumn(name = "application_id")
    private Application application;

    private Integer score; // Percentage (e.g. 80)

    private Integer correctCount;

    private Integer totalQuestions;

    private Boolean passed;

    private LocalDateTime attemptDate = LocalDateTime.now();

    public TestAttempt() {
    }

    public TestAttempt(Student student, TestAssessment testAssessment, Application application,
                       Integer score, Integer correctCount, Integer totalQuestions, Boolean passed) {
        this.student = student;
        this.testAssessment = testAssessment;
        this.application = application;
        this.score = score;
        this.correctCount = correctCount;
        this.totalQuestions = totalQuestions;
        this.passed = passed;
        this.attemptDate = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public TestAssessment getTestAssessment() {
        return testAssessment;
    }

    public void setTestAssessment(TestAssessment testAssessment) {
        this.testAssessment = testAssessment;
    }

    public Application getApplication() {
        return application;
    }

    public void setApplication(Application application) {
        this.application = application;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Boolean getPassed() {
        return passed;
    }

    public void setPassed(Boolean passed) {
        this.passed = passed;
    }

    public LocalDateTime getAttemptDate() {
        return attemptDate;
    }

    public void setAttemptDate(LocalDateTime attemptDate) {
        this.attemptDate = attemptDate;
    }
}
