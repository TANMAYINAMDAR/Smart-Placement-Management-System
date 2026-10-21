package com.placement.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tests")
public class TestAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job; // optional, can be tied to a specific job or general skill test

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String skillCategory; // e.g. "Core Java", "Aptitude & Logical", "SQL & Database"

    private Integer totalQuestions = 5;

    @Column(nullable = false)
    private Integer passingScore = 60; // percentage, e.g. 60%

    private Integer durationMinutes = 15;

    @Column(length = 1000)
    private String description;

    @OneToMany(mappedBy = "testAssessment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<TestQuestion> questions = new ArrayList<>();

    public TestAssessment() {
    }

    public TestAssessment(Job job, String title, String skillCategory, Integer totalQuestions, Integer passingScore, Integer durationMinutes, String description) {
        this.job = job;
        this.title = title;
        this.skillCategory = skillCategory;
        this.totalQuestions = totalQuestions;
        this.passingScore = passingScore;
        this.durationMinutes = durationMinutes;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Job getJob() {
        return job;
    }

    public void setJob(Job job) {
        this.job = job;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSkillCategory() {
        return skillCategory;
    }

    public void setSkillCategory(String skillCategory) {
        this.skillCategory = skillCategory;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Integer getPassingScore() {
        return passingScore;
    }

    public void setPassingScore(Integer passingScore) {
        this.passingScore = passingScore;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<TestQuestion> getQuestions() {
        return questions;
    }

    public void setQuestions(List<TestQuestion> questions) {
        this.questions = questions;
    }

    public void addQuestion(TestQuestion question) {
        questions.add(question);
        question.setTestAssessment(this);
    }
}
