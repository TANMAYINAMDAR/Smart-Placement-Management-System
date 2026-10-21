package com.placement.dto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardStats {

    private long totalStudents;
    private long placedStudents;
    private long unplacedStudents;
    private long inProcessStudents;
    private double placementRate; // Percentage e.g. 75.5%

    private long totalCompanies;
    private long activeJobs;
    private long totalApplications;
    private long totalInterviews;

    private double averagePackage;
    private double highestPackage;

    private List<BranchStat> branchWiseStats;
    private Map<String, Long> applicationStatusCounts = new HashMap<>();

    public static class BranchStat {
        private String branch;
        private long total;
        private long placed;
        private double placementRate;

        public BranchStat() {
        }

        public BranchStat(String branch, long total, long placed, double placementRate) {
            this.branch = branch;
            this.total = total;
            this.placed = placed;
            this.placementRate = placementRate;
        }

        public String getBranch() {
            return branch;
        }

        public void setBranch(String branch) {
            this.branch = branch;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getPlaced() {
            return placed;
        }

        public void setPlaced(long placed) {
            this.placed = placed;
        }

        public double getPlacementRate() {
            return placementRate;
        }

        public void setPlacementRate(double placementRate) {
            this.placementRate = placementRate;
        }
    }

    public AdminDashboardStats() {
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getPlacedStudents() {
        return placedStudents;
    }

    public void setPlacedStudents(long placedStudents) {
        this.placedStudents = placedStudents;
    }

    public long getUnplacedStudents() {
        return unplacedStudents;
    }

    public void setUnplacedStudents(long unplacedStudents) {
        this.unplacedStudents = unplacedStudents;
    }

    public long getInProcessStudents() {
        return inProcessStudents;
    }

    public void setInProcessStudents(long inProcessStudents) {
        this.inProcessStudents = inProcessStudents;
    }

    public double getPlacementRate() {
        return placementRate;
    }

    public void setPlacementRate(double placementRate) {
        this.placementRate = placementRate;
    }

    public long getTotalCompanies() {
        return totalCompanies;
    }

    public void setTotalCompanies(long totalCompanies) {
        this.totalCompanies = totalCompanies;
    }

    public long getActiveJobs() {
        return activeJobs;
    }

    public void setActiveJobs(long activeJobs) {
        this.activeJobs = activeJobs;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getTotalInterviews() {
        return totalInterviews;
    }

    public void setTotalInterviews(long totalInterviews) {
        this.totalInterviews = totalInterviews;
    }

    public double getAveragePackage() {
        return averagePackage;
    }

    public void setAveragePackage(double averagePackage) {
        this.averagePackage = averagePackage;
    }

    public double getHighestPackage() {
        return highestPackage;
    }

    public void setHighestPackage(double highestPackage) {
        this.highestPackage = highestPackage;
    }

    public List<BranchStat> getBranchWiseStats() {
        return branchWiseStats;
    }

    public void setBranchWiseStats(List<BranchStat> branchWiseStats) {
        this.branchWiseStats = branchWiseStats;
    }

    public Map<String, Long> getApplicationStatusCounts() {
        return applicationStatusCounts;
    }

    public void setApplicationStatusCounts(Map<String, Long> applicationStatusCounts) {
        this.applicationStatusCounts = applicationStatusCounts;
    }
}
