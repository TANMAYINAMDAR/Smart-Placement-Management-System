package com.placement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String title;

    @Column(length = 3000)
    private String description;

    private String jobType = "FULL_TIME"; // "FULL_TIME", "INTERNSHIP"

    private Double salary; // e.g. 12.5 (in LPA)

    private String location;

    @Column(nullable = false)
    private Double minimumCgpa = 6.0;

    @Column(length = 1000)
    private String eligibleBranches; // e.g. "Computer Science, Information Technology, Electronics"

    @Column(length = 1500)
    private String requiredSkills; // e.g. "Java, Spring Boot, MySQL, REST API"

    private String applicationDeadline;

    private Boolean active = true;

    private LocalDateTime postedDate = LocalDateTime.now();

    public Job() {
    }

    public Job(Company company, String title, String description, String jobType, Double salary,
               String location, Double minimumCgpa, String eligibleBranches, String requiredSkills,
               String applicationDeadline) {
        this.company = company;
        this.title = title;
        this.description = description;
        this.jobType = jobType;
        this.salary = salary;
        this.location = location;
        this.minimumCgpa = minimumCgpa;
        this.eligibleBranches = eligibleBranches;
        this.requiredSkills = requiredSkills;
        this.applicationDeadline = applicationDeadline;
        this.active = true;
        this.postedDate = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getMinimumCgpa() {
        return minimumCgpa;
    }

    public void setMinimumCgpa(Double minimumCgpa) {
        this.minimumCgpa = minimumCgpa;
    }

    public String getEligibleBranches() {
        return eligibleBranches;
    }

    public void setEligibleBranches(String eligibleBranches) {
        this.eligibleBranches = eligibleBranches;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public String getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(String applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getPostedDate() {
        return postedDate;
    }

    public void setPostedDate(LocalDateTime postedDate) {
        this.postedDate = postedDate;
    }
}
