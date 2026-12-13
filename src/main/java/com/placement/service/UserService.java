
package com.placement.service;

import com.placement.dto.AuthResponse;
import com.placement.dto.LoginRequest;
import com.placement.dto.RegisterRequest;
import com.placement.exception.BadRequestException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Company;
import com.placement.model.Student;
import com.placement.model.User;
import com.placement.repository.CompanyRepository;
import com.placement.repository.StudentRepository;
import com.placement.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import com.placement.security.JwtService;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    @Transactional
    public AuthResponse authenticate(LoginRequest loginRequest) {

        String normalizedEmail =
                loginRequest.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new BadRequestException("Invalid email or password"));

        String storedPassword = user.getPassword();
        String enteredPassword = loginRequest.getPassword();

        boolean passwordMatches;

        if (storedPassword != null && storedPassword.startsWith("$2")) {
            passwordMatches =
                    passwordEncoder.matches(enteredPassword, storedPassword);
        } else {
            // Temporary support for old plain-text demo accounts.
            passwordMatches = storedPassword != null
                    && storedPassword.equals(enteredPassword);

            if (passwordMatches) {
                user.setPassword(passwordEncoder.encode(enteredPassword));
                userRepository.save(user);
            }
        }

        if (!passwordMatches) {
            throw new BadRequestException("Invalid email or password");
        }

        if (loginRequest.getRole() != null
                && !loginRequest.getRole().isBlank()
                && !user.getRole().equalsIgnoreCase(loginRequest.getRole())) {

            throw new BadRequestException(
                    "Role mismatch: Account is registered as " + user.getRole());
        }

        Long studentId = null;
        Long companyId = null;

        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            Optional<Student> studentOpt =
                    studentRepository.findByUserId(user.getId());

            if (studentOpt.isPresent()) {
                studentId = studentOpt.get().getId();
            }

        } else if ("RECRUITER".equalsIgnoreCase(user.getRole())) {
            Optional<Company> companyOpt =
                    companyRepository.findByRecruiterEmail(user.getEmail());

            if (companyOpt.isPresent()) {
                companyId = companyOpt.get().getId();
            }
        }

        AuthResponse response = new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getPhone(),
                studentId,
                companyId,
                "Login successful"
        );

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
        );

        response.setToken(token);

        return response;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {

        String normalizedEmail =
                req.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException(
                    "An account with this email already exists");
        }

        String role = req.getRole().trim().toUpperCase();

        // Public registration must never create an ADMIN account.
        if (!role.equals("STUDENT") && !role.equals("RECRUITER")) {
            throw new BadRequestException(
                    "Role must be STUDENT or RECRUITER");
        }

        String hashedPassword =
                passwordEncoder.encode(req.getPassword());

        User user = new User(
                req.getName(),
                normalizedEmail,
                hashedPassword,
                role,
                req.getPhone()
        );

        user = userRepository.save(user);

        Long studentId = null;
        Long companyId = null;

        if ("STUDENT".equals(role)) {

            Student student = new Student(
                    user,
                    req.getName(),
                    normalizedEmail,
                    req.getPhone(),
                    req.getRollNumber() != null
                            ? req.getRollNumber()
                            : "ROLL-" + System.currentTimeMillis() % 10000,
                    req.getCollege() != null
                            ? req.getCollege()
                            : "Institute of Engineering & Technology",
                    req.getBranch() != null && !req.getBranch().isBlank()
                            ? req.getBranch()
                            : "Computer Science",
                    req.getCgpa() != null ? req.getCgpa() : 7.5,
                    85.0,
                    82.0,
                    req.getGraduationYear() != null
                            ? req.getGraduationYear()
                            : 2026,
                    req.getSkills() != null
                            ? req.getSkills()
                            : "Java, Spring Boot, MySQL",
                    req.getResumeUrl(),
                    "NOT_PLACED"
            );

            student = studentRepository.save(student);
            studentId = student.getId();

        } else if ("RECRUITER".equals(role)) {

            String companyName =
                    req.getCompanyName() != null
                            && !req.getCompanyName().isBlank()
                            ? req.getCompanyName()
                            : "Tech Solutions Ltd";

            Company company = new Company(
                    companyName,
                    req.getIndustry() != null
                            ? req.getIndustry()
                            : "Information Technology",
                    req.getLocation() != null
                            ? req.getLocation()
                            : "Bangalore, India",
                    req.getWebsite() != null
                            ? req.getWebsite()
                            : "https://techsolutions.example.com",
                    normalizedEmail,
                    req.getPhone(),
                    req.getDescription() != null
                            ? req.getDescription()
                            : "Innovative enterprise software provider."
            );

            company = companyRepository.save(company);
            companyId = company.getId();
        }

        AuthResponse response = new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getPhone(),
                studentId,
                companyId,
                "Registration successful"
        );

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
        );

        response.setToken(token);

        return response;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + id));
    }
}
