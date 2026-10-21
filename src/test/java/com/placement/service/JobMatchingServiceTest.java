package com.placement.service;

import com.placement.dto.JobMatchResult;
import com.placement.model.Job;
import com.placement.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class JobMatchingServiceTest {

    private JobMatchingService jobMatchingService;
    private EligibilityService eligibilityService;

    @BeforeEach
    void setUp() {
        jobMatchingService = new JobMatchingService();
        eligibilityService = new EligibilityService();
        ReflectionTestUtils.setField(jobMatchingService, "eligibilityService", eligibilityService);
    }

    @Test
    @DisplayName("Should accurately calculate match score and identify skill gaps")
    void testAnalyzeMatch() {
        Student student = new Student();
        student.setCgpa(8.5);
        student.setBranch("Computer Science");
        student.setSkills("Java, Spring Boot, MySQL");

        Job job = new Job();
        job.setMinimumCgpa(7.5);
        job.setEligibleBranches("Computer Science");
        job.setRequiredSkills("Java, Spring Boot, MySQL, Docker, Kubernetes"); // 3 of 5 matched = 60%

        JobMatchResult match = jobMatchingService.analyzeMatch(student, job);

        assertNotNull(match);
        assertTrue(match.getMatchedSkills().contains("java"));
        assertTrue(match.getMatchedSkills().contains("spring boot"));
        assertTrue(match.getMatchedSkills().contains("mysql"));
        assertTrue(match.getSkillGaps().contains("docker"));
        assertTrue(match.getSkillGaps().contains("kubernetes"));
        assertTrue(match.getMatchScore() >= 60.0);
        assertEquals("MEDIUM_MATCH", match.getCompatibilityRating());
    }
}
