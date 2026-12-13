
package com.placement.service;

import com.placement.dto.ApplicationRequest;
import com.placement.dto.ApplicationStatusUpdateRequest;
import com.placement.dto.EligibilityResult;
import com.placement.dto.JobMatchResult;
import com.placement.exception.BadRequestException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Application;
import com.placement.model.Job;
import com.placement.model.Student;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.JobRepository;
import com.placement.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private EligibilityService eligibilityService;

    @Autowired
    private JobMatchingService jobMatchingService;

    private boolean sameEmail(String email1, String email2) {
        return email1 != null && email2 != null
                && email1.trim().equalsIgnoreCase(email2.trim());
    }

    private void verifyStudentOwnership(
            Student student, String requesterEmail, boolean isAdmin) {

        if (isAdmin) {
            return;
        }

        if (student.getUser() == null ||
                !sameEmail(student.getUser().getEmail(), requesterEmail)) {
            throw new AccessDeniedException(
                    "You are not allowed to access this student's records.");
        }
    }

    private void verifyRecruiterOwnership(
            Job job, String requesterEmail, boolean isAdmin) {

        if (isAdmin) {
            return;
        }

        if (job.getCompany() == null ||
                !sameEmail(
                        job.getCompany().getRecruiterEmail(),
                        requesterEmail)) {

            throw new AccessDeniedException(
                    "You are not allowed to access applications for this job.");
        }
    }

    @Transactional
    public Application applyForJob(
            ApplicationRequest req,
            String requesterEmail,
            boolean isAdmin) {

        Student student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with id: " + req.getStudentId()));

        verifyStudentOwnership(student, requesterEmail, isAdmin);

        Job job = jobRepository.findById(req.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job not found with id: " + req.getJobId()));

        if (applicationRepository.existsByStudentIdAndJobId(
                student.getId(), job.getId())) {

            throw new BadRequestException(
                    "You have already submitted an application for this position.");
        }

        // Run automated screening and matching logic.
        EligibilityResult eligibility =
                eligibilityService.checkEligibility(student, job);

        JobMatchResult match =
                jobMatchingService.analyzeMatch(student, job);

        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setIsEligible(eligibility.isEligible());
        application.setMatchScore(match.getMatchScore());
        application.setStatus("APPLIED");
        application.setNotes(req.getNotes());

        Application saved = applicationRepository.save(application);

        // Update student placement status to IN_PROCESS if NOT_PLACED.
        if ("NOT_PLACED".equalsIgnoreCase(student.getPlacementStatus())) {
            student.setPlacementStatus("IN_PROCESS");
            studentRepository.save(student);
        }

        return saved;
    }

    public List<Application> getApplicationsByStudent(
            Long studentId,
            String requesterEmail,
            boolean isAdmin) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with id: " + studentId));

        verifyStudentOwnership(student, requesterEmail, isAdmin);

        return applicationRepository.findByStudentId(studentId);
    }

    public List<Application> getApplicationsByJob(
            Long jobId,
            String requesterEmail,
            boolean isAdmin) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job not found with id: " + jobId));

        verifyRecruiterOwnership(job, requesterEmail, isAdmin);

        return applicationRepository.findByJobId(jobId);
    }

    public List<Application> getApplicationsByRecruiterEmail(
            String email,
            String requesterEmail,
            boolean isAdmin) {

        if (!isAdmin && !sameEmail(email, requesterEmail)) {
            throw new AccessDeniedException(
                    "You cannot view another recruiter's applications.");
        }

        return applicationRepository.findAll()
                .stream()
                .filter(application ->
                        application.getJob() != null
                                && application.getJob().getCompany() != null
                                && sameEmail(
                                application.getJob().getCompany()
                                        .getRecruiterEmail(),
                                requesterEmail))
                .toList();
    }

    public Application getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application not found with id: " + id));
    }

    @Transactional
    public Application updateApplicationStatus(
            Long id,
            ApplicationStatusUpdateRequest req,
            String requesterEmail,
            boolean isAdmin) {

        Application application = getApplicationById(id);

        verifyRecruiterOwnership(
                application.getJob(), requesterEmail, isAdmin);

        String newStatus = req.getStatus().toUpperCase().trim();
        application.setStatus(newStatus);

        if (req.getNotes() != null && !req.getNotes().isBlank()) {
            application.setNotes(req.getNotes());
        }

        // If the student is selected, update the placement profile.
        if ("SELECTED".equals(newStatus)) {
            Student student = application.getStudent();

            student.setPlacementStatus("PLACED");

            if (application.getJob() != null
                    && application.getJob().getCompany() != null) {

                student.setSelectedCompany(
                        application.getJob().getCompany().getName());

                student.setPackageLpa(
                        application.getJob().getSalary());
            }

            studentRepository.save(student);
        }

        return applicationRepository.save(application);
    }

    public void deleteApplication(Long id) {
        if (!applicationRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Application not found with id: " + id);
        }

        applicationRepository.deleteById(id);
    }
}
