package com.placement.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "interviews")
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    private String roundName = "Technical Round"; // e.g. "Technical Round", "HR Round", "Managerial Round"

    @Column(nullable = false)
    private LocalDate interviewDate;

    @Column(nullable = false)
    private LocalTime interviewTime;

    private String mode = "ONLINE"; // "ONLINE", "IN_PERSON"

    private String meetingLinkOrVenue;

    private String interviewerName;

    @Column(nullable = false)
    private String status = "SCHEDULED"; // "SCHEDULED", "COMPLETED", "CANCELLED"

    @Column(length = 1500)
    private String feedback;

    private String result = "PENDING"; // "PENDING", "SELECTED", "REJECTED"

    public Interview() {
    }

    public Interview(Application application, String roundName, LocalDate interviewDate, LocalTime interviewTime,
                     String mode, String meetingLinkOrVenue, String interviewerName) {
        this.application = application;
        this.roundName = roundName;
        this.interviewDate = interviewDate;
        this.interviewTime = interviewTime;
        this.mode = (mode != null) ? mode : "ONLINE";
        this.meetingLinkOrVenue = meetingLinkOrVenue;
        this.interviewerName = interviewerName;
        this.status = "SCHEDULED";
        this.result = "PENDING";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Application getApplication() {
        return application;
    }

    public void setApplication(Application application) {
        this.application = application;
    }

    public String getRoundName() {
        return roundName;
    }

    public void setRoundName(String roundName) {
        this.roundName = roundName;
    }

    public LocalDate getInterviewDate() {
        return interviewDate;
    }

    public void setInterviewDate(LocalDate interviewDate) {
        this.interviewDate = interviewDate;
    }

    public LocalTime getInterviewTime() {
        return interviewTime;
    }

    public void setInterviewTime(LocalTime interviewTime) {
        this.interviewTime = interviewTime;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getMeetingLinkOrVenue() {
        return meetingLinkOrVenue;
    }

    public void setMeetingLinkOrVenue(String meetingLinkOrVenue) {
        this.meetingLinkOrVenue = meetingLinkOrVenue;
    }

    public String getInterviewerName() {
        return interviewerName;
    }

    public void setInterviewerName(String interviewerName) {
        this.interviewerName = interviewerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
