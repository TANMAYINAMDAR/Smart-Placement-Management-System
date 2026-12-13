
package com.placement.controller;

import com.placement.dto.JobMatchResult;
import com.placement.model.Student;
import com.placement.service.JobMatchingService;
import com.placement.service.StudentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private JobMatchingService jobMatchingService;

    @GetMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<List<Student>> getAllStudents(
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) String status) {

        List<Student> students =
                studentService.getAllStudents(branch, status);

        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Student> getStudentById(
            @PathVariable Long id) {

        Student student = studentService.getStudentById(id);

        return ResponseEntity.ok(student);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Student> getStudentByUserId(
            @PathVariable Long userId) {

        Student student = studentService.getStudentByUserId(userId);

        return ResponseEntity.ok(student);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Student> createStudent(
            @RequestBody Student student) {

        Student saved = studentService.saveStudent(student);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @RequestBody Student student) {

        Student updated = studentService.updateStudent(id, student);

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/recommendations")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<JobMatchResult>> getJobRecommendations(
            @PathVariable Long id) {

        Student student = studentService.getStudentById(id);

        List<JobMatchResult> recommendations =
                jobMatchingService.getRecommendedJobsForStudent(student);

        return ResponseEntity.ok(recommendations);
    }
}
