
package com.placement.controller;

import com.placement.dto.ApplicationRequest;
import com.placement.dto.ApplicationStatusUpdateRequest;
import com.placement.model.Application;
import com.placement.service.ApplicationService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    @PostMapping("/apply")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<Application> applyForJob(
            @Valid @RequestBody ApplicationRequest request,
            Authentication authentication) {

        Application saved = applicationService.applyForJob(
                request,
                authentication.getName(),
                isAdmin(authentication)
        );

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Application> getApplicationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                applicationService.getApplicationById(id));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<Application>> getApplicationsByStudent(
            @PathVariable Long studentId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByStudent(
                        studentId,
                        authentication.getName(),
                        isAdmin(authentication)
                ));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<List<Application>> getApplicationsByJob(
            @PathVariable Long jobId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByJob(
                        jobId,
                        authentication.getName(),
                        isAdmin(authentication)
                ));
    }

    @GetMapping("/recruiter/{email}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<List<Application>> getApplicationsByRecruiter(
            @PathVariable String email,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByRecruiterEmail(
                        email,
                        authentication.getName(),
                        isAdmin(authentication)
                ));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<Application> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request,
            Authentication authentication) {

        Application updated =
                applicationService.updateApplicationStatus(
                        id,
                        request,
                        authentication.getName(),
                        isAdmin(authentication)
                );

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long id) {

        applicationService.deleteApplication(id);

        return ResponseEntity.noContent().build();
    }
}
