package com.placement.service;

import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Student;
import com.placement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    public List<Student> getAllStudents(String branch, String status) {
        if (branch != null && !branch.isBlank() && !branch.equalsIgnoreCase("ALL")) {
            return studentRepository.findByBranch(branch);
        }
        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
            return studentRepository.findByPlacementStatus(status);
        }
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    public Student getStudentByUserId(Long userId) {
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user id: " + userId));
    }

    public Student getStudentByEmail(String email) {
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with email: " + email));
    }

    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, Student updated) {
        Student existing = getStudentById(id);
        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getPhone() != null) existing.setPhone(updated.getPhone());
        if (updated.getRollNumber() != null) existing.setRollNumber(updated.getRollNumber());
        if (updated.getCollege() != null) existing.setCollege(updated.getCollege());
        if (updated.getBranch() != null) existing.setBranch(updated.getBranch());
        if (updated.getCgpa() != null) existing.setCgpa(updated.getCgpa());
        if (updated.getTenthPercentage() != null) existing.setTenthPercentage(updated.getTenthPercentage());
        if (updated.getTwelfthPercentage() != null) existing.setTwelfthPercentage(updated.getTwelfthPercentage());
        if (updated.getGraduationYear() != null) existing.setGraduationYear(updated.getGraduationYear());
        if (updated.getSkills() != null) existing.setSkills(updated.getSkills());
        if (updated.getResumeUrl() != null) existing.setResumeUrl(updated.getResumeUrl());
        if (updated.getPlacementStatus() != null) existing.setPlacementStatus(updated.getPlacementStatus());
        if (updated.getSelectedCompany() != null) existing.setSelectedCompany(updated.getSelectedCompany());
        if (updated.getPackageLpa() != null) existing.setPackageLpa(updated.getPackageLpa());
        return studentRepository.save(existing);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }
}
