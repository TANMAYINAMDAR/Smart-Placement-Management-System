package com.placement.repository;

import com.placement.model.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationId(Long applicationId);
    List<Interview> findByApplicationStudentId(Long studentId);
    List<Interview> findByApplicationJobId(Long jobId);
    List<Interview> findByApplicationJobCompanyRecruiterEmail(String recruiterEmail);
    long countByStatus(String status);
}
