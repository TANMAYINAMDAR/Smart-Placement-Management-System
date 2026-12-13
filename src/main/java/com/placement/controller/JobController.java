
package com.placement.controller;

import com.placement.model.Job;
import com.placement.model.Student;
import com.placement.service.JobMatchingService;
import com.placement.service.JobService;
import com.placement.service.StudentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private JobMatchingService jobMatchingService;

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<List<Job>> getAllJobs(
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(required = false) String search) {

        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(jobService.searchJobs(search));
        }

        return ResponseEntity.ok(
                jobService.getAllJobs(activeOnly != null ? activeOnly : true));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {

        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<List<Job>> getJobsByCompany(
            @PathVariable Long companyId) {

        return ResponseEntity.ok(
                jobService.getJobsByCompanyId(companyId));
    }

    @GetMapping("/recruiter/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Job>> getJobsByRecruiter(
            @PathVariable String email) {

        return ResponseEntity.ok(
                jobService.getJobsByRecruiterEmail(email));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<Job> createJob(@RequestBody Job job) {

        Job saved = jobService.createJob(job);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<Job> updateJob(
            @PathVariable Long id,
            @RequestBody Job job) {

        Job updated = jobService.updateJob(id, job);

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {

        jobService.deleteJob(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/ranked-applicants")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<List<JobMatchingService.RankedApplicant>>
    getRankedApplicants(@PathVariable Long id) {

        Job job = jobService.getJobById(id);

        List<Student> allStudents =
                studentService.getAllStudents(null, null);

        List<JobMatchingService.RankedApplicant> ranked =
                jobMatchingService.rankApplicantsForJob(job, allStudents);

        return ResponseEntity.ok(ranked);
    }
}
