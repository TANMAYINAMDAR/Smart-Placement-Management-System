package com.placement.service;

import com.placement.dto.EligibilityResult;
import com.placement.model.Job;
import com.placement.model.Student;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EligibilityService {

    public EligibilityResult checkEligibility(Student student, Job job) {
        EligibilityResult result = new EligibilityResult();
        List<String> reasons = new ArrayList<>();

        if (student == null || job == null) {
            result.setEligible(false);
            result.setVerdict("Ineligible - Missing student or job data");
            return result;
        }

        // 1. CGPA Criterion Check
        Double studentCgpa = (student.getCgpa() != null) ? student.getCgpa() : 0.0;
        Double minCgpa = (job.getMinimumCgpa() != null) ? job.getMinimumCgpa() : 0.0;
        boolean cgpaEligible = studentCgpa >= minCgpa;

        result.setStudentCgpa(studentCgpa);
        result.setMinimumCgpa(minCgpa);
        result.setCgpaEligible(cgpaEligible);

        if (cgpaEligible) {
            reasons.add(String.format("CGPA criteria met: Candidate has %.2f (minimum required: %.2f)", studentCgpa, minCgpa));
        } else {
            reasons.add(String.format("CGPA criteria NOT met: Candidate has %.2f (minimum required: %.2f)", studentCgpa, minCgpa));
        }

        // 2. Branch Criterion Check
        String studentBranch = (student.getBranch() != null) ? student.getBranch().trim() : "";
        result.setStudentBranch(studentBranch);

        String eligibleBranchesStr = job.getEligibleBranches();
        List<String> eligibleBranchesList = parseCommaList(eligibleBranchesStr);
        result.setEligibleBranches(eligibleBranchesList);

        boolean branchEligible = false;
        if (eligibleBranchesList.isEmpty() ||
            eligibleBranchesList.stream().anyMatch(b -> b.equalsIgnoreCase("All") || b.equalsIgnoreCase("Any") || b.equalsIgnoreCase("All Branches"))) {
            branchEligible = true;
            reasons.add("Branch criteria met: Open to all departments and branches");
        } else {
            branchEligible = eligibleBranchesList.stream()
                    .anyMatch(b -> b.equalsIgnoreCase(studentBranch));
            if (branchEligible) {
                reasons.add(String.format("Branch criteria met: '%s' is an eligible branch", studentBranch));
            } else {
                reasons.add(String.format("Branch criteria NOT met: '%s' is not listed among eligible branches (%s)",
                        studentBranch, String.join(", ", eligibleBranchesList)));
            }
        }
        result.setBranchEligible(branchEligible);

        // 3. Required Skills Match Check
        Set<String> studentSkills = normalizeSkills(student.getSkills());
        Set<String> requiredSkills = normalizeSkills(job.getRequiredSkills());

        Set<String> matchedSkills = new HashSet<>(studentSkills);
        matchedSkills.retainAll(requiredSkills);

        Set<String> missingSkills = new HashSet<>(requiredSkills);
        missingSkills.removeAll(studentSkills);

        double matchPct = 100.0;
        if (!requiredSkills.isEmpty()) {
            matchPct = ((double) matchedSkills.size() / requiredSkills.size()) * 100.0;
        }

        result.setMatchedSkills(matchedSkills);
        result.setMissingSkills(missingSkills);
        result.setMatchPercentage(Math.round(matchPct * 10.0) / 10.0);

        // Required skill threshold: at least 50% match if skills are specified
        boolean skillsEligible = requiredSkills.isEmpty() || (matchedSkills.size() >= Math.ceil(requiredSkills.size() * 0.5));
        result.setSkillsEligible(skillsEligible);

        if (skillsEligible) {
            reasons.add(String.format("Skills criteria met: %d of %d required skills matched (%.1f%% match)",
                    matchedSkills.size(), requiredSkills.size(), matchPct));
        } else {
            reasons.add(String.format("Skills criteria NOT met: Only %d of %d required skills matched (%.1f%% match - minimum 50%% needed)",
                    matchedSkills.size(), requiredSkills.size(), matchPct));
        }

        // Overall Eligibility
        boolean overallEligible = cgpaEligible && branchEligible && skillsEligible;
        result.setEligible(overallEligible);
        result.setReasons(reasons);

        if (overallEligible) {
            result.setVerdict("Eligible - Candidate satisfies all academic and technical requirements.");
        } else {
            List<String> failedCriteria = new ArrayList<>();
            if (!cgpaEligible) failedCriteria.add("CGPA");
            if (!branchEligible) failedCriteria.add("Branch");
            if (!skillsEligible) failedCriteria.add("Required Skills");
            result.setVerdict("Ineligible - Did not meet criteria for: " + String.join(", ", failedCriteria));
        }

        return result;
    }

    public List<String> parseCommaList(String input) {
        if (input == null || input.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public Set<String> normalizeSkills(String skillsStr) {
        if (skillsStr == null || skillsStr.isBlank()) {
            return Collections.emptySet();
        }
        Set<String> normalized = new HashSet<>();
        for (String item : skillsStr.split(",")) {
            String skill = item.trim().toLowerCase();
            if (!skill.isEmpty()) {
                // Canonicalize common skill aliases
                if (skill.equals("js")) skill = "javascript";
                if (skill.equals("ts")) skill = "typescript";
                if (skill.equals("py")) skill = "python";
                if (skill.equals("spring") || skill.equals("springboot")) skill = "spring boot";
                if (skill.equals("reactjs")) skill = "react";
                if (skill.equals("nodejs")) skill = "node.js";
                if (skill.equals("rest") || skill.equals("restful")) skill = "rest api";
                normalized.add(skill);
            }
        }
        return normalized;
    }
}
