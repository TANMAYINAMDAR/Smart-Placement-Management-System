package com.placement.repository;

import com.placement.model.TestAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestAttemptRepository extends JpaRepository<TestAttempt, Long> {
    List<TestAttempt> findByStudentId(Long studentId);
    List<TestAttempt> findByTestAssessmentId(Long testId);
    List<TestAttempt> findByApplicationId(Long applicationId);
}
