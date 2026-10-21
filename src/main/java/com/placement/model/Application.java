package com.placement.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "applications",
       uniqueConstraints = {@UniqueConstraint(columnNames = {"student_id", "job_id"})})
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    private LocalDate appliedDate = LocalDate.now();

    @Column(nullable = false)
    private String status = "APPLIED"; // "APPLIED", "SHORTLISTED", "TEST_SCHEDULED", "TEST_CLEARED", "INTERVIEW_SCHEDULED", "SELECTED", "REJECTED"

    private Double matchScore; // 0.0 - 100.0

    private Boolean isEligible = true;

    @Column(length = 1000)
    private String notes;

    public Application() {
    }

    public Application(Student student, Job job, String status, Double matchScore, Boolean isEligible) {
        this.student = student;
        this.job = job;
        this.status = (status != null) ? status : "APPLIED";
        this.matchScore = matchScore;
        this.isEligible = isEligible;
        this.appliedDate = LocalDate.now();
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

    public Job getJob() {
        return job;
    }

    public void setJob(Job job) {
        this.job = job;
    }

    public LocalDate getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(LocalDate appliedDate) {
        this.appliedDate = appliedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Double matchScore) {
        this.matchScore = matchScore;
    }

    public Boolean getIsEligible() {
        return isEligible;
    }

    public void setIsEligible(Boolean isEligible) {
        this.isEligible = isEligible;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
