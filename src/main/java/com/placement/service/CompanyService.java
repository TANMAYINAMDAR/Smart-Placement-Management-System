package com.placement.service;

import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Company;
import com.placement.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Company getCompanyById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    public Company getCompanyByRecruiterEmail(String email) {
        return companyRepository.findByRecruiterEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found for recruiter email: " + email));
    }

    public Company saveCompany(Company company) {
        return companyRepository.save(company);
    }

    public Company updateCompany(Long id, Company updated) {
        Company existing = getCompanyById(id);
        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getIndustry() != null) existing.setIndustry(updated.getIndustry());
        if (updated.getLocation() != null) existing.setLocation(updated.getLocation());
        if (updated.getWebsite() != null) existing.setWebsite(updated.getWebsite());
        if (updated.getRecruiterPhone() != null) existing.setRecruiterPhone(updated.getRecruiterPhone());
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        return companyRepository.save(existing);
    }

    public void deleteCompany(Long id) {
        if (!companyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Company not found with id: " + id);
        }
        companyRepository.deleteById(id);
    }
}
