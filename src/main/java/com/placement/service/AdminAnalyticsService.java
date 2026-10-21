package com.placement.service;

import com.placement.dto.AdminDashboardStats;
import com.placement.model.Application;
import com.placement.model.Student;
import com.placement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminAnalyticsService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    public AdminDashboardStats getDashboardStats() {
        AdminDashboardStats stats = new AdminDashboardStats();

        List<Student> students = studentRepository.findAll();
        long totalStudents = students.size();
        long placedStudents = students.stream().filter(s -> "PLACED".equalsIgnoreCase(s.getPlacementStatus())).count();
        long inProcessStudents = students.stream().filter(s -> "IN_PROCESS".equalsIgnoreCase(s.getPlacementStatus())).count();
        long unplacedStudents = totalStudents - placedStudents - inProcessStudents;
        if (unplacedStudents < 0) unplacedStudents = 0;

        double placementRate = (totalStudents > 0)
                ? Math.round(((double) placedStudents / totalStudents) * 1000.0) / 10.0
                : 0.0;

        stats.setTotalStudents(totalStudents);
        stats.setPlacedStudents(placedStudents);
        stats.setUnplacedStudents(unplacedStudents);
        stats.setInProcessStudents(inProcessStudents);
        stats.setPlacementRate(placementRate);

        stats.setTotalCompanies(companyRepository.count());
        stats.setActiveJobs(jobRepository.findByActiveTrue().size());
        stats.setTotalApplications(applicationRepository.count());
        stats.setTotalInterviews(interviewRepository.count());

        // Salary metrics for placed students
        List<Double> packages = students.stream()
                .filter(s -> "PLACED".equalsIgnoreCase(s.getPlacementStatus()) && s.getPackageLpa() != null && s.getPackageLpa() > 0)
                .map(Student::getPackageLpa)
                .collect(Collectors.toList());

        double avgSalary = packages.isEmpty() ? 0.0 : packages.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double maxSalary = packages.isEmpty() ? 0.0 : packages.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);

        stats.setAveragePackage(Math.round(avgSalary * 10.0) / 10.0);
        stats.setHighestPackage(Math.round(maxSalary * 10.0) / 10.0);

        // Branch-wise statistics
        Map<String, List<Student>> branchGroup = students.stream()
                .collect(Collectors.groupingBy(s -> (s.getBranch() != null ? s.getBranch() : "General")));

        List<AdminDashboardStats.BranchStat> branchStats = new ArrayList<>();
        for (Map.Entry<String, List<Student>> entry : branchGroup.entrySet()) {
            String branch = entry.getKey();
            List<Student> bStudents = entry.getValue();
            long bTotal = bStudents.size();
            long bPlaced = bStudents.stream().filter(s -> "PLACED".equalsIgnoreCase(s.getPlacementStatus())).count();
            double bRate = (bTotal > 0) ? Math.round(((double) bPlaced / bTotal) * 1000.0) / 10.0 : 0.0;
            branchStats.add(new AdminDashboardStats.BranchStat(branch, bTotal, bPlaced, bRate));
        }
        stats.setBranchWiseStats(branchStats);

        // Application status breakdown
        List<Application> applications = applicationRepository.findAll();
        Map<String, Long> statusCounts = applications.stream()
                .collect(Collectors.groupingBy(
                        a -> (a.getStatus() != null ? a.getStatus() : "APPLIED"),
                        Collectors.counting()
                ));
        stats.setApplicationStatusCounts(statusCounts);

        return stats;
    }
}
