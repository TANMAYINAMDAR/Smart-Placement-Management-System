
package com.placement.controller;

import com.placement.dto.TestResultResponse;
import com.placement.dto.TestSubmitRequest;
import com.placement.model.TestAssessment;
import com.placement.model.TestAttempt;
import com.placement.service.TestAssessmentService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
@CrossOrigin(origins = "*")
public class TestController {

    @Autowired
    private TestAssessmentService testAssessmentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<List<TestAssessment>> getAllTests() {

        return ResponseEntity.ok(
                testAssessmentService.getAllTests());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<TestAssessment> getTestById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                testAssessmentService.getTestById(id));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<List<TestAssessment>> getTestsByJob(
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                testAssessmentService.getTestsByJob(jobId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TestAssessment> createTest(
            @RequestBody TestAssessment test) {

        TestAssessment saved =
                testAssessmentService.saveTest(test);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<TestResultResponse> submitTest(
            @PathVariable Long id,
            @Valid @RequestBody TestSubmitRequest request) {

        TestResultResponse response =
                testAssessmentService.evaluateAndSubmitTest(id, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/attempts/student/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TestAttempt>> getStudentAttempts(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                testAssessmentService.getAttemptsByStudent(studentId));
    }
}
