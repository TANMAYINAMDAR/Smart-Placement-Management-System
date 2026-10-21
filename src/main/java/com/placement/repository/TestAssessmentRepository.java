package com.placement.repository;

import com.placement.model.TestAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestAssessmentRepository extends JpaRepository<TestAssessment, Long> {
    List<TestAssessment> findByJobId(Long jobId);
    List<TestAssessment> findBySkillCategoryIgnoreCase(String skillCategory);
}
