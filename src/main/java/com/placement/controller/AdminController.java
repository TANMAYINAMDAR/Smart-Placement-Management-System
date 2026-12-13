
package com.placement.controller;

import com.placement.dto.AdminDashboardStats;
import com.placement.service.AdminAnalyticsService;
import com.placement.config.DataInitializer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminAnalyticsService adminAnalyticsService;

    @Autowired
    private DataInitializer dataInitializer;

    @GetMapping("/stats")
    public ResponseEntity<AdminDashboardStats> getDashboardStats() {
        return ResponseEntity.ok(
                adminAnalyticsService.getDashboardStats()
        );
    }

    @PostMapping("/seed-sample-data")
    public ResponseEntity<Map<String, String>> seedSampleData() {

        dataInitializer.seedData();

        Map<String, String> response = new HashMap<>();
        response.put(
                "message",
                "Sample placement data successfully initialized."
        );

        return ResponseEntity.ok(response);
    }
}
