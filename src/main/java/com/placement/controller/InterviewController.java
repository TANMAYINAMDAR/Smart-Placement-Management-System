
package com.placement.controller;

import com.placement.dto.InterviewResultRequest;
import com.placement.dto.InterviewScheduleRequest;
import com.placement.model.Interview;
import com.placement.service.InterviewService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@CrossOrigin(origins = "*")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @PostMapping("/schedule")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<Interview> scheduleInterview(
            @Valid @RequestBody InterviewScheduleRequest request) {

        Interview interview = interviewService.scheduleInterview(request);

        return new ResponseEntity<>(interview, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Interview> getInterviewById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                interviewService.getInterviewById(id));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Interview>> getInterviewsByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                interviewService.getInterviewsByStudent(studentId));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Interview>> getInterviewsByJob(
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                interviewService.getInterviewsByJob(jobId));
    }

    @GetMapping("/recruiter/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Interview>> getInterviewsByRecruiter(
            @PathVariable String email) {

        return ResponseEntity.ok(
                interviewService.getInterviewsByRecruiterEmail(email));
    }

    @PutMapping("/{id}/result")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Interview> recordInterviewResult(
            @PathVariable Long id,
            @Valid @RequestBody InterviewResultRequest request) {

        Interview updated =
                interviewService.recordInterviewResult(id, request);

        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cancelInterview(
            @PathVariable Long id) {

        interviewService.cancelInterview(id);

        return ResponseEntity.noContent().build();
    }
}
