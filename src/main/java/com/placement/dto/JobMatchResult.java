package com.placement.dto;

import com.placement.model.Job;
import java.util.HashSet;
import java.util.Set;

public class JobMatchResult {

    private Job job;
    private Double matchScore;
    private Set<String> matchedSkills = new HashSet<>();
    private Set<String> skillGaps = new HashSet<>();
    private EligibilityResult eligibility;
    private String compatibilityRating; // "HIGH_MATCH" (>=75%), "MEDIUM_MATCH" (50-74%), "LOW_MATCH" (<50%)

    public JobMatchResult() {
    }

    public JobMatchResult(Job job, Double matchScore, Set<String> matchedSkills, Set<String> skillGaps,
                          EligibilityResult eligibility, String compatibilityRating) {
        this.job = job;
        this.matchScore = matchScore;
        this.matchedSkills = matchedSkills;
        this.skillGaps = skillGaps;
        this.eligibility = eligibility;
        this.compatibilityRating = compatibilityRating;
    }

    public Job getJob() {
        return job;
    }

    public void setJob(Job job) {
        this.job = job;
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

    public EligibilityResult getEligibility() {
        return eligibility;
    }

    public void setEligibility(EligibilityResult eligibility) {
        this.eligibility = eligibility;
    }

    public String getCompatibilityRating() {
        return compatibilityRating;
    }

    public void setCompatibilityRating(String compatibilityRating) {
        this.compatibilityRating = compatibilityRating;
    }
}
