package com.placement.config;

import com.placement.model.*;
import com.placement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;


@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private TestAssessmentRepository testAssessmentRepository;

    @Autowired
    private TestQuestionRepository testQuestionRepository;

    @Autowired
    private TestAttemptRepository testAttemptRepository;

    @Autowired
    private InterviewRepository interviewRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0 && jobRepository.count() == 0) {
            seedData();
        } else {
            System.out.println(">>> Existing database detected. Skipping sample data initialization.");
        }
    }

    @Transactional
    public void seedData() {
        System.out.println(">>> Clearing existing data for clean seed...");
        interviewRepository.deleteAll();
        testAttemptRepository.deleteAll();
        testQuestionRepository.deleteAll();
        testAssessmentRepository.deleteAll();
        applicationRepository.deleteAll();
        jobRepository.deleteAll();
        studentRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();

        System.out.println(">>> Seeding Smart Placement Management System sample data...");

        // 1. Create Users (BCrypt encrypted passwords)

        User admin = new User(
                "Dr. Ramesh Sharma (TPO)",
                "admin@placement.edu",
                passwordEncoder.encode("admin123"),
                "ADMIN",
                "+91 98765 43210"
        );

        User recGoogle = new User(
                "Siddharth Roy (Google Talent Lead)",
                "google.recruiter@google.com",
                passwordEncoder.encode("recruiter123"),
                "RECRUITER",
                "+91 98111 22334"
        );

        User recMsft = new User(
                "Kavita Mehta (Microsoft Recruiting)",
                "microsoft.recruiter@microsoft.com",
                passwordEncoder.encode("recruiter123"),
                "RECRUITER",
                "+91 98222 33445"
        );

        User recTcs = new User(
                "Rajesh Nair (TCS Campus Connect)",
                "tcs.recruiter@tcs.com",
                passwordEncoder.encode("recruiter123"),
                "RECRUITER",
                "+91 98333 44556"
        );

        User uArjun = new User(
                "Arjun Sharma",
                "arjun.sharma@student.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "+91 91234 56789"
        );

        User uPriya = new User(
                "Priya Patel",
                "priya.patel@student.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "+91 92345 67890"
        );

        User uRohit = new User(
                "Rohit Verma",
                "rohit.verma@student.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "+91 93456 78901"
        );

        User uSneha = new User(
                "Sneha Reddy",
                "sneha.reddy@student.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "+91 94567 89012"
        );

        User uVikram = new User(
                "Vikram Singh",
                "vikram.singh@student.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "+91 95678 90123"
        );

        User uAnanya = new User(
                "Ananya Iyer",
                "ananya.iyer@student.edu",
                passwordEncoder.encode("student123"),
                "STUDENT",
                "+91 96789 01234"
        );

        userRepository.saveAll(List.of(
                admin, recGoogle, recMsft, recTcs,
                uArjun, uPriya, uRohit, uSneha, uVikram, uAnanya
        ));

        // 2. Create Companies
        Company google = new Company(
                "Google LLC",
                "Technology & Cloud",
                "Bangalore, India",
                "https://careers.google.com",
                "google.recruiter@google.com",
                "+91 98111 22334",
                "Global leader in search, cloud systems, AI research, and scalable enterprise platforms."
        );
        Company microsoft = new Company(
                "Microsoft Corporation",
                "Software & Cloud Services",
                "Hyderabad, India",
                "https://careers.microsoft.com",
                "microsoft.recruiter@microsoft.com",
                "+91 98222 33445",
                "Pioneering cloud computing, enterprise productivity, Windows, Azure, and developer tooling."
        );
        Company tcs = new Company(
                "Tata Consultancy Services",
                "IT Services & Consulting",
                "Mumbai, India",
                "https://tcs.com/careers",
                "tcs.recruiter@tcs.com",
                "+91 98333 44556",
                "Multinational information technology services and consulting giant operating across 46 countries."
        );
        Company amazon = new Company(
                "Amazon AWS",
                "E-Commerce & Cloud Computing",
                "Bangalore, India",
                "https://amazon.jobs",
                "aws.recruiter@amazon.com",
                "+91 98444 55667",
                "World leader in e-commerce, cloud infrastructure (AWS), distributed storage, and robotics."
        );

        companyRepository.saveAll(List.of(google, microsoft, tcs, amazon));

        // 3. Create Students
        Student sArjun = new Student(
                uArjun, "Arjun Sharma", "arjun.sharma@student.edu", "+91 91234 56789",
                "CS202201", "Institute of Engineering & Technology", "Computer Science",
                9.2, 94.5, 92.0, 2026,
                "Java, Spring Boot, MySQL, REST API, Docker, React, Git",
                "https://drive.google.com/resume/arjun-sharma", "PLACED"
        );
        sArjun.setSelectedCompany("Google LLC");
        sArjun.setPackageLpa(24.5);

        Student sPriya = new Student(
                uPriya, "Priya Patel", "priya.patel@student.edu", "+91 92345 67890",
                "IT202214", "Institute of Engineering & Technology", "Information Technology",
                8.6, 89.0, 88.5, 2026,
                "Java, Spring Boot, MySQL, AWS, Python, Kafka, Docker",
                "https://drive.google.com/resume/priya-patel", "IN_PROCESS"
        );

        Student sRohit = new Student(
                uRohit, "Rohit Verma", "rohit.verma@student.edu", "+91 93456 78901",
                "EC202230", "Institute of Engineering & Technology", "Electronics & Communication",
                7.4, 82.0, 80.0, 2026,
                "C++, Python, Embedded C, SQL, Linux, Git",
                "https://drive.google.com/resume/rohit-verma", "IN_PROCESS"
        );
        Student sSneha = new Student(
                uSneha, "Sneha Reddy", "sneha.reddy@student.edu", "+91 94567 89012",
                "CS202242", "Institute of Engineering & Technology", "Computer Science",
                8.9, 91.0, 90.0, 2026,
                "React, JavaScript, TypeScript, HTML, CSS, MySQL, Node.js",
                "https://drive.google.com/resume/sneha-reddy", "PLACED"
        );
        sSneha.setSelectedCompany("Microsoft Corporation");
        sSneha.setPackageLpa(21.0);

        Student sVikram = new Student(
                uVikram, "Vikram Singh", "vikram.singh@student.edu", "+91 95678 90123",
                "ME202208", "Institute of Engineering & Technology", "Mechanical Engineering",
                6.8, 78.0, 75.0, 2026,
                "AutoCAD, SolidWorks, Python, MATLAB, Git",
                "https://drive.google.com/resume/vikram-singh", "NOT_PLACED"
        );

        Student sAnanya = new Student(
                uAnanya, "Ananya Iyer", "ananya.iyer@student.edu", "+91 96789 01234",
                "CS202275", "Institute of Engineering & Technology", "Computer Science",
                8.2, 86.5, 84.0, 2026,
                "Java, Spring Boot, REST API, MySQL, Microservices, Docker",
                "https://drive.google.com/resume/ananya-iyer", "IN_PROCESS"
        );

        studentRepository.saveAll(List.of(sArjun, sPriya, sRohit, sSneha, sVikram, sAnanya));

        // 4. Create Jobs
        Job job1 = new Job(
                google,
                "Backend Software Development Engineer",
                "We are seeking an enthusiastic backend engineer to build scalable microservices and distributed storage systems using Java, Spring Boot, and MySQL.",
                "FULL_TIME",
                24.5,
                "Bangalore, India",
                8.0,
                "Computer Science, Information Technology",
                "Java, Spring Boot, MySQL, REST API, Docker",
                "2026-11-30"
        );

        Job job2 = new Job(
                microsoft,
                "Frontend UI/UX Engineer",
                "Join Microsoft Azure Portal team to craft responsive, intuitive, and high-performance web experiences using modern JavaScript, TypeScript, and React.",
                "FULL_TIME",
                21.0,
                "Hyderabad, India",
                7.5,
                "Computer Science, Information Technology",
                "React, JavaScript, TypeScript, HTML, CSS",
                "2026-12-15"
        );

        Job job3 = new Job(
                google,
                "Cloud Solutions Architect Intern",
                "Support enterprise cloud migration architectures, container deployment pipelines, and cloud observability tools.",
                "INTERNSHIP",
                8.5,
                "Bangalore, India",
                7.0,
                "Computer Science, Information Technology, Electronics",
                "AWS, Docker, Linux, Python",
                "2026-12-05"
        );

        Job job4 = new Job(
                tcs,
                "Associate Software Engineer (Digital)",
                "Develop enterprise business solutions, banking APIs, and robust transactional backends across client infrastructure.",
                "FULL_TIME",
                7.2,
                "Mumbai / Pune, India",
                6.5,
                "All Branches",
                "Java, SQL, Git",
                "2026-12-31"
        );

        Job job5 = new Job(
                amazon,
                "DevOps & Infrastructure Automation Engineer",
                "Design and maintain CI/CD pipelines, container orchestration with Kubernetes, and automated infrastructure deployment.",
                "FULL_TIME",
                18.0,
                "Bangalore, India",
                7.5,
                "Computer Science, Information Technology, Electronics",
                "AWS, Docker, Linux, Python, CI/CD",
                "2026-11-25"
        );

        jobRepository.saveAll(List.of(job1, job2, job3, job4, job5));

        // 5. Create Tests & Assessment Questions
        TestAssessment testJava = new TestAssessment(
                job1,
                "Java & Spring Boot Technical Assessment",
                "Core Java & Spring Boot",
                5,
                60,
                15,
                "Standard 5-question technical screening evaluating object-oriented programming, Spring Boot dependency injection, and JPA."
        );
        testAssessmentRepository.save(testJava);

        createJavaQuestions(testJava);

        TestAssessment testAptitude = new TestAssessment(
                job4,
                "Campus Quantitative & Logical Aptitude Test",
                "Quantitative Aptitude",
                5,
                50,
                20,
                "Measures logical reasoning, mathematical ability, data interpretation, and problem solving."
        );
        testAssessmentRepository.save(testAptitude);

        createAptitudeQuestions(testAptitude);

        TestAssessment testSql = new TestAssessment(
                null,
                "Relational Database & SQL Proficiency Test",
                "Database & SQL",
                4,
                60,
                15,
                "Covers relational database normalization, joins, indexing, and transactional consistency (ACID)."
        );
        testAssessmentRepository.save(testSql);

        createSqlQuestions(testSql);

        // 6. Create Applications
        Application app1 = new Application(sArjun, job1, "SELECTED", 100.0, true);
        app1.setNotes("Exceptional candidate. Cleared technical screening and final interview with top scores.");

        Application app2 = new Application(sPriya, job1, "INTERVIEW_SCHEDULED", 90.0, true);
        app2.setNotes("Passed online assessment with 85% score. Scheduled for Technical Round 1.");

        Application app3 = new Application(sSneha, job2, "SELECTED", 100.0, true);
        app3.setNotes("Superb frontend portfolio and clear communication in HR and System Design rounds.");

        Application app4 = new Application(sAnanya, job1, "TEST_SCHEDULED", 90.0, true);
        app4.setNotes("Eligible profile. Online coding assessment link generated.");

        Application app5 = new Application(sRohit, job4, "SHORTLISTED", 75.0, true);
        app5.setNotes("Profile shortlisted based on academic performance and aptitude.");

        Application app6 = new Application(sVikram, job1, "REJECTED", 20.0, false);
        app6.setNotes("Did not meet minimum CGPA (6.8 vs required 8.0) and missing required backend skills.");

        applicationRepository.saveAll(List.of(app1, app2, app3, app4, app5, app6));

        // 7. Create Interviews
        Interview int1 = new Interview(
                app2,
                "Technical Round 1 - Backend & Architecture",
                LocalDate.now().plusDays(2),
                LocalTime.of(14, 30),
                "ONLINE",
                "https://meet.google.com/placement-int-pry",
                "Siddharth Roy (Senior Staff Engineer)"
        );

        Interview int2 = new Interview(
                app1,
                "Final Executive Hiring Round",
                LocalDate.now().minusDays(5),
                LocalTime.of(11, 0),
                "ONLINE",
                "https://meet.google.com/placement-int-arj",
                "Sundar V. (VP Engineering)"
        );
        int2.setStatus("COMPLETED");
        int2.setResult("SELECTED");
        int2.setFeedback("Superb algorithmic depth and clean architectural thinking. Recommended for immediate hire.");

        Interview int3 = new Interview(
                app3,
                "Frontend Design & Culture Fit Interview",
                LocalDate.now().minusDays(3),
                LocalTime.of(16, 0),
                "ONLINE",
                "https://teams.microsoft.com/l/meetup-join/sneha",
                "Kavita Mehta & Tech Panel"
        );
        int3.setStatus("COMPLETED");
        int3.setResult("SELECTED");
        int3.setFeedback("Flawless CSS/React knowledge and high collaborative energy.");

        interviewRepository.saveAll(List.of(int1, int2, int3));

        System.out.println(">>> Sample data successfully populated into MySQL placement_db!");
    }

    private void createJavaQuestions(TestAssessment test) {
        List<TestQuestion> qList = List.of(
                new TestQuestion(
                        "Which Spring Boot annotation is used to mark a class as a RESTful web controller?",
                        "@Controller",
                        "@RestController",
                        "@Service",
                        "@Repository",
                        "B",
                        "@RestController combines @Controller and @ResponseBody, automatically serializing response objects to JSON."
                ),
                new TestQuestion(
                        "In JPA/Hibernate, which annotation specifies that a field's value is automatically generated by an identity column in MySQL?",
                        "@GeneratedValue(strategy = GenerationType.AUTO)",
                        "@GeneratedValue(strategy = GenerationType.IDENTITY)",
                        "@GeneratedValue(strategy = GenerationType.SEQUENCE)",
                        "@GeneratedValue(strategy = GenerationType.TABLE)",
                        "B",
                        "GenerationType.IDENTITY utilizes MySQL's AUTO_INCREMENT feature to assign primary keys."
                ),
                new TestQuestion(
                        "What is the difference between @Autowired and constructor injection in modern Spring?",
                        "Constructor injection promotes immutability and facilitates unit testing without Spring context",
                        "@Autowired is faster at runtime",
                        "Constructor injection cannot inject repositories",
                        "There is no difference",
                        "A",
                        "Constructor injection guarantees all required dependencies are initialized and makes classes easy to test with mock objects."
                ),
                new TestQuestion(
                        "Which HTTP status code is most appropriate for a resource successfully created via a POST request?",
                        "200 OK",
                        "201 Created",
                        "204 No Content",
                        "302 Found",
                        "B",
                        "HTTP 201 Created signifies that the request succeeded and a new resource has been provisioned."
                ),
                new TestQuestion(
                        "Which Java 8+ Stream method is used to eliminate duplicate elements based on their equals() contract?",
                        "filter()",
                        "distinct()",
                        "reduce()",
                        "collect()",
                        "B",
                        "Stream.distinct() returns a stream consisting of unique elements according to Object.equals()."
                )
        );
        for (TestQuestion q : qList) {
            q.setTestAssessment(test);
        }
        testQuestionRepository.saveAll(qList);
    }

    private void createAptitudeQuestions(TestAssessment test) {
        List<TestQuestion> qList = List.of(
                new TestQuestion(
                        "A train running at 72 km/h crosses a platform 200m long in 20 seconds. What is the length of the train?",
                        "150 m",
                        "200 m",
                        "250 m",
                        "300 m",
                        "B",
                        "Speed = 72 * (5/18) = 20 m/s. Total distance in 20s = 400m. Train length = 400 - 200 = 200m."
                ),
                new TestQuestion(
                        "If A can finish a work in 10 days and B in 15 days, in how many days can they finish working together?",
                        "5 days",
                        "6 days",
                        "7.5 days",
                        "8 days",
                        "B",
                        "1/10 + 1/15 = 5/30 = 1/6. Hence, 6 days together."
                ),
                new TestQuestion(
                        "Find the next number in the sequence: 3, 7, 15, 31, 63, ?",
                        "125",
                        "127",
                        "129",
                        "131",
                        "B",
                        "Each number is 2 * previous + 1. 2 * 63 + 1 = 127."
                ),
                new TestQuestion(
                        "What is 15% of 80 plus 25% of 160?",
                        "48",
                        "52",
                        "56",
                        "60",
                        "B",
                        "15% of 80 = 12. 25% of 160 = 40. 12 + 40 = 52."
                ),
                new TestQuestion(
                        "In a code language, if 'CAT' is coded as '3120', what is the code for 'DOG'?",
                        "4147",
                        "4157",
                        "4167",
                        "5157",
                        "B",
                        "D=4, O=15, G=7 -> 4157."
                )
        );
        for (TestQuestion q : qList) {
            q.setTestAssessment(test);
        }
        testQuestionRepository.saveAll(qList);
    }

    private void createSqlQuestions(TestAssessment test) {
        List<TestQuestion> qList = List.of(
                new TestQuestion(
                        "Which SQL clause is used to filter rows AFTER an aggregate function has been calculated?",
                        "WHERE",
                        "HAVING",
                        "GROUP BY",
                        "ORDER BY",
                        "B",
                        "HAVING filters groups created by GROUP BY after aggregations, whereas WHERE filters individual rows before grouping."
                ),
                new TestQuestion(
                        "What is the property that ensures database transactions are either fully completed or completely aborted?",
                        "Atomicity",
                        "Consistency",
                        "Isolation",
                        "Durability",
                        "A",
                        "Atomicity is the 'all-or-nothing' principle of ACID transactions."
                ),
                new TestQuestion(
                        "Which JOIN returns all records from the left table and matched records from the right table?",
                        "INNER JOIN",
                        "LEFT JOIN",
                        "RIGHT JOIN",
                        "CROSS JOIN",
                        "B",
                        "LEFT JOIN returns all rows from the left table and matching rows from the right table (or NULL if no match)."
                ),
                new TestQuestion(
                        "Which SQL keyword is used to remove duplicates from query results?",
                        "UNIQUE",
                        "DISTINCT",
                        "FILTER",
                        "SEPARATE",
                        "B",
                        "SELECT DISTINCT eliminates duplicate rows from the final query result set."
                )
        );
        for (TestQuestion q : qList) {
            q.setTestAssessment(test);
        }
        testQuestionRepository.saveAll(qList);
    }
}
