package com.placement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmartPlacementManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartPlacementManagementSystemApplication.class, args);
        System.out.println("==================================================================");
        System.out.println("   SMART PLACEMENT MANAGEMENT SYSTEM READY ON http://localhost:8080");
        System.out.println("==================================================================");
    }
}
