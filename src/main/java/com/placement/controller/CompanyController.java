
package com.placement.controller;

import com.placement.model.Company;
import com.placement.service.CompanyService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "*")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    // All authenticated roles can view companies.
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<List<Company>> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER', 'ADMIN')")
    public ResponseEntity<Company> getCompanyById(
            @PathVariable Long id) {

        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    // Admin only until recruiter ownership checks are implemented.
    @GetMapping("/recruiter/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Company> getCompanyByRecruiterEmail(
            @PathVariable String email) {

        return ResponseEntity.ok(
                companyService.getCompanyByRecruiterEmail(email)
        );
    }

    // Company creation is handled by admin.
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Company> createCompany(
            @RequestBody Company company) {

        Company saved = companyService.saveCompany(company);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // Admin only until company ownership verification is implemented.
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Company> updateCompany(
            @PathVariable Long id,
            @RequestBody Company company) {

        Company updated = companyService.updateCompany(id, company);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCompany(
            @PathVariable Long id) {

        companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }
}
