package com.placement.repository;

import com.placement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
    Optional<Student> findByUserId(Long userId);
    List<Student> findByBranch(String branch);
    List<Student> findByPlacementStatus(String placementStatus);
    long countByPlacementStatus(String placementStatus);
}
