package com.placement.service;

import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Company;
import com.placement.model.Job;
import com.placement.repository.CompanyRepository;
import com.placement.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private CompanyRepository companyRepository;

    public List<Job> getAllJobs(Boolean activeOnly) {
        if (activeOnly != null && activeOnly) {
            return jobRepository.findByActiveTrue();
        }
        return jobRepository.findAll();
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    public List<Job> getJobsByCompanyId(Long companyId) {
        return jobRepository.findByCompanyId(companyId);
    }

    public List<Job> getJobsByRecruiterEmail(String email) {
        return jobRepository.findByCompanyRecruiterEmail(email);
    }

    public List<Job> searchJobs(String query) {
        if (query == null || query.isBlank()) {
            return jobRepository.findByActiveTrue();
        }
        return jobRepository.findByTitleContainingIgnoreCaseOrRequiredSkillsContainingIgnoreCase(query, query);
    }

    public Job createJob(Job job) {
        if (job.getCompany() != null && job.getCompany().getId() != null) {
            Company company = companyRepository.findById(job.getCompany().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + job.getCompany().getId()));
            job.setCompany(company);
        }
        if (job.getPostedDate() == null) {
            job.setPostedDate(LocalDateTime.now());
        }
        if (job.getActive() == null) {
            job.setActive(true);
        }
        return jobRepository.save(job);
    }

    public Job updateJob(Long id, Job updated) {
        Job existing = getJobById(id);
        if (updated.getTitle() != null) existing.setTitle(updated.getTitle());
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        if (updated.getJobType() != null) existing.setJobType(updated.getJobType());
        if (updated.getSalary() != null) existing.setSalary(updated.getSalary());
        if (updated.getLocation() != null) existing.setLocation(updated.getLocation());
        if (updated.getMinimumCgpa() != null) existing.setMinimumCgpa(updated.getMinimumCgpa());
        if (updated.getEligibleBranches() != null) existing.setEligibleBranches(updated.getEligibleBranches());
        if (updated.getRequiredSkills() != null) existing.setRequiredSkills(updated.getRequiredSkills());
        if (updated.getApplicationDeadline() != null) existing.setApplicationDeadline(updated.getApplicationDeadline());
        if (updated.getActive() != null) existing.setActive(updated.getActive());
        return jobRepository.save(existing);
    }

    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job not found with id: " + id);
        }
        jobRepository.deleteById(id);
    }
}
