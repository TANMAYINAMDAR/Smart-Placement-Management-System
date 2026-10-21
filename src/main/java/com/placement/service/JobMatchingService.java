package com.placement.service;

import com.placement.dto.EligibilityResult;
import com.placement.dto.JobMatchResult;
import com.placement.model.Job;
import com.placement.model.Student;
import com.placement.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobMatchingService {

    @Autowired
    private EligibilityService eligibilityService;

    @Autowired
    private JobRepository jobRepository;

    public JobMatchResult analyzeMatch(Student student, Job job) {
        EligibilityResult eligibility = eligibilityService.checkEligibility(student, job);

        Set<String> studentSkills = eligibilityService.normalizeSkills(student.getSkills());
        Set<String> requiredSkills = eligibilityService.normalizeSkills(job.getRequiredSkills());

        Set<String> matchedSkills = new HashSet<>(studentSkills);
        matchedSkills.retainAll(requiredSkills);

        Set<String> skillGaps = new HashSet<>(requiredSkills);
        skillGaps.removeAll(studentSkills);

        double score = 100.0;
        if (!requiredSkills.isEmpty()) {
            score = ((double) matchedSkills.size() / requiredSkills.size()) * 100.0;
        }

        // Apply bonus or penalty based on CGPA buffer
        if (job.getMinimumCgpa() != null && student.getCgpa() != null) {
            double cgpaDiff = student.getCgpa() - job.getMinimumCgpa();
            if (cgpaDiff > 1.0) {
                score = Math.min(100.0, score + 5.0);
            } else if (cgpaDiff < 0) {
                score = Math.max(0.0, score - 15.0);
            }
        }

        double finalScore = Math.round(score * 10.0) / 10.0;

        String rating;
        if (finalScore >= 75.0) {
            rating = "HIGH_MATCH";
        } else if (finalScore >= 50.0) {
            rating = "MEDIUM_MATCH";
        } else {
            rating = "LOW_MATCH";
        }

        return new JobMatchResult(job, finalScore, matchedSkills, skillGaps, eligibility, rating);
    }

    public List<JobMatchResult> getRecommendedJobsForStudent(Student student) {
        List<Job> activeJobs = jobRepository.findByActiveTrue();
        return activeJobs.stream()
                .map(job -> analyzeMatch(student, job))
                .sorted(Comparator.comparing(JobMatchResult::getMatchScore).reversed())
                .collect(Collectors.toList());
    }

    public List<RankedApplicant> rankApplicantsForJob(Job job, List<Student> students) {
        return students.stream()
                .map(student -> {
                    JobMatchResult match = analyzeMatch(student, job);
                    return new RankedApplicant(student, match.getMatchScore(), match.getMatchedSkills(),
                            match.getSkillGaps(), match.getEligibility().isEligible());
                })
                .sorted(Comparator.comparing(RankedApplicant::isEligible).reversed()
                        .thenComparing(RankedApplicant::getMatchScore, Comparator.reverseOrder())
                        .thenComparing(a -> a.getStudent().getCgpa(), Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public static class RankedApplicant {
        private Student student;
        private Double matchScore;
        private Set<String> matchedSkills;
        private Set<String> skillGaps;
        private boolean eligible;

        public RankedApplicant() {
        }

        public RankedApplicant(Student student, Double matchScore, Set<String> matchedSkills, Set<String> skillGaps, boolean eligible) {
            this.student = student;
            this.matchScore = matchScore;
            this.matchedSkills = matchedSkills;
            this.skillGaps = skillGaps;
            this.eligible = eligible;
        }

        public Student getStudent() {
            return student;
        }

        public void setStudent(Student student) {
            this.student = student;
        }

        public Double getMatchScore() {
            return matchScore;
        }

        public void setMatchScore(Double matchScore) {
            this.matchScore = matchScore;
        }

        public Set<String> getMatchedSkills() {
            return matchedSkills;
        }

        public void setMatchedSkills(Set<String> matchedSkills) {
            this.matchedSkills = matchedSkills;
        }

        public Set<String> getSkillGaps() {
            return skillGaps;
        }

        public void setSkillGaps(Set<String> skillGaps) {
            this.skillGaps = skillGaps;
        }

        public boolean isEligible() {
            return eligible;
        }

        public void setEligible(boolean eligible) {
            this.eligible = eligible;
        }
    }
}
