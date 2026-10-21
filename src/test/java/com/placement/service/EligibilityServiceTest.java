package com.placement.service;

import com.placement.dto.EligibilityResult;
import com.placement.model.Job;
import com.placement.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EligibilityServiceTest {

    private EligibilityService eligibilityService;

    @BeforeEach
    void setUp() {
        eligibilityService = new EligibilityService();
    }

    @Test
    @DisplayName("Should pass eligibility when student meets CGPA, Branch, and Skills requirements")
    void testEligibleCandidate() {
        Student student = new Student();
        student.setCgpa(8.5);
        student.setBranch("Computer Science");
        student.setSkills("Java, Spring Boot, MySQL, REST API");

        Job job = new Job();
        job.setMinimumCgpa(7.0);
        job.setEligibleBranches("Computer Science, Information Technology");
        job.setRequiredSkills("Java, Spring Boot, MySQL");

        EligibilityResult result = eligibilityService.checkEligibility(student, job);

        assertTrue(result.isEligible(), "Student should be eligible");
        assertTrue(result.isCgpaEligible());
        assertTrue(result.isBranchEligible());
        assertTrue(result.isSkillsEligible());
        assertEquals(100.0, result.getMatchPercentage());
        assertEquals(3, result.getMatchedSkills().size());
        assertTrue(result.getMissingSkills().isEmpty());
    }

    @Test
    @DisplayName("Should fail eligibility when CGPA is below minimum threshold")
    void testIneligibleDueToCgpa() {
        Student student = new Student();
        student.setCgpa(6.5);
        student.setBranch("Computer Science");
        student.setSkills("Java, Spring Boot, MySQL");

        Job job = new Job();
        job.setMinimumCgpa(7.5);
        job.setEligibleBranches("Computer Science, Information Technology");
        job.setRequiredSkills("Java, MySQL");

        EligibilityResult result = eligibilityService.checkEligibility(student, job);

        assertFalse(result.isEligible(), "Student should be ineligible due to low CGPA");
        assertFalse(result.isCgpaEligible());
        assertTrue(result.isBranchEligible());
        assertTrue(result.isSkillsEligible());
    }

    @Test
    @DisplayName("Should fail eligibility when Branch is not included in eligible branches")
    void testIneligibleDueToBranch() {
        Student student = new Student();
        student.setCgpa(8.0);
        student.setBranch("Mechanical Engineering");
        student.setSkills("Java, Python");

        Job job = new Job();
        job.setMinimumCgpa(7.0);
        job.setEligibleBranches("Computer Science, Information Technology");
        job.setRequiredSkills("Java");

        EligibilityResult result = eligibilityService.checkEligibility(student, job);

        assertFalse(result.isEligible(), "Student should be ineligible due to Branch mismatch");
        assertTrue(result.isCgpaEligible());
        assertFalse(result.isBranchEligible());
    }

    @Test
    @DisplayName("Should support 'All Branches' wildcard for branch eligibility")
    void testAllBranchesWildcard() {
        Student student = new Student();
        student.setCgpa(8.0);
        student.setBranch("Civil Engineering");
        student.setSkills("Java, SQL");

        Job job = new Job();
        job.setMinimumCgpa(6.0);
        job.setEligibleBranches("All Branches");
        job.setRequiredSkills("Java, SQL");

        EligibilityResult result = eligibilityService.checkEligibility(student, job);

        assertTrue(result.isEligible());
        assertTrue(result.isBranchEligible());
    }
}
