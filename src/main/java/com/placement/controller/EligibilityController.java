
package com.placement.controller;

import com.placement.dto.EligibilityResult;
import com.placement.dto.JobMatchResult;
import com.placement.model.Job;
import com.placement.model.Student;
import com.placement.service.EligibilityService;
import com.placement.service.JobMatchingService;
import com.placement.service.JobService;
import com.placement.service.StudentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/eligibility")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class EligibilityController {

    @Autowired
    private EligibilityService eligibilityService;

    @Autowired
    private JobMatchingService jobMatchingService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private JobService jobService;

    @GetMapping("/check")
    public ResponseEntity<EligibilityResult> checkEligibility(
            @RequestParam Long studentId,
            @RequestParam Long jobId) {

        Student student = studentService.getStudentById(studentId);
        Job job = jobService.getJobById(jobId);

        EligibilityResult result =
                eligibilityService.checkEligibility(student, job);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/match")
    public ResponseEntity<JobMatchResult> getJobMatchAnalysis(
            @RequestParam Long studentId,
            @RequestParam Long jobId) {

        Student student = studentService.getStudentById(studentId);
        Job job = jobService.getJobById(jobId);

        JobMatchResult result =
                jobMatchingService.analyzeMatch(student, job);

        return ResponseEntity.ok(result);
    }
}
