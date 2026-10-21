# Smart Placement Management System

A full-stack, enterprise-grade campus placement and recruitment portal built with **Java**, **Spring Boot**, **MySQL**, **RESTful APIs**, and modern **vanilla JavaScript / HTML5 / CSS3**.

---

## 🚀 Key Highlights & Capabilities

- **Automated Eligibility Screening Engine**: Multi-dimensional evaluation checking academic thresholds (minimum CGPA), departmental eligibility (with wildcard support for `"All Branches"`), and technical skill prerequisites.
- **Intelligent Job-Matching & Ranking**: Tokenized skill normalization with synonym mapping (e.g. `k8s` → `kubernetes`, `springboot` → `spring boot`), computing match percentages, identifying skill gaps, assigning compatibility badges (`HIGH_MATCH`, `MEDIUM_MATCH`, `LOW_MATCH`), and ranking jobs for students and applicants for recruiters.
- **Role-Based Portals**:
  - **Student Portal**: Profile management, personalized job recommendations with match breakdowns, one-click eligibility checks, direct job applications, online technical assessment test-taker, and interview tracking.
  - **Recruiter Portal**: Post and manage job requisitions, view ranked applicants sorted by match percentage, schedule multi-round interviews (online/in-person), and update candidate hiring stages.
  - **TPO Placement Admin Dashboard**: Real-time KPI analytics (placement rate, highest/average packages, branch-wise placements), student directory filtering, application pipeline monitoring, and one-click data re-seeding.
- **Built-in MCQ Assessment Engine**: Technical and aptitude tests linked to job postings, timed online test-taking, automatic score evaluation, and pass/fail recording in candidate records.
- **Interactive Multi-round Interview Scheduling**: Support for online meeting links (Google Meet, Zoom, Teams) or campus venues, interviewer assignment, structured feedback, and round outcomes.

---

## 🛠️ Technology Stack

| Layer | Technology | Details |
|---|---|---|
| **Backend Framework** | Java 24, Spring Boot | Spring MVC, Spring Data JPA, Hibernate ORM |
| **Persistence** | MySQL 8.0 | InnoDB engine, relational integrity, foreign keys, schema auto-migration |
| **Architecture** | RESTful Micro-architecture | Controller-Service-Repository DTO pattern, separation of concerns |
| **Frontend** | HTML5, Modern CSS3, JavaScript (ES6+) | Glassmorphism design system, responsive UI, zero external heavy frontend frameworks |
| **Testing** | JUnit 5, Mockito | Unit tests for eligibility screening and ranking logic |
| **Build & Tooling** | Apache Maven | Maven Wrapper (`mvnw`), executable fat JAR packaging |

---

## 🏛️ System Architecture

```
┌────────────────────────────────────────────────────────────────────────┐
│                        Modern Frontend Web Client                      │
│      (HTML5 / Responsive CSS3 / Vanilla ES6 Modular JavaScript)       │
├──────────────────┬───────────────────────┬─────────────────────────────┤
│  Student Portal  │   Recruiter Portal    │   TPO Admin Analytics Portal│
└─────────┬────────┴───────────┬───────────┴──────────────┬──────────────┘
          │                    │                          │
          ▼                    ▼                          ▼
┌────────────────────────────────────────────────────────────────────────┐
│                        Spring Boot REST API Layer                      │
│  AuthController │ JobController │ StudentController │ AdminController  │
│  EligibilityCtrl│ AppController │ TestController    │ InterviewCtrl    │
├────────────────────────────────────────────────────────────────────────┤
│                           Core Service Layer                           │
│  ┌─────────────────────────┐         ┌──────────────────────────────┐  │
│  │ EligibilityService      │         │ JobMatchingService           │  │
│  │ - CGPA evaluation       │         │ - Normalized skill parsing   │  │
│  │ - Branch wildcard check │         │ - Match % calculation        │  │
│  │ - Skill gap detection   │         │ - Applicant / Job ranking    │  │
│  └─────────────────────────┘         └──────────────────────────────┘  │
│  ApplicationService │ InterviewService │ TestService │ AdminService    │
├────────────────────────────────────────────────────────────────────────┤
│                      Spring Data JPA Repositories                      │
│  UserRepository │ StudentRepository │ JobRepository │ AppRepository    │
│  TestRepository │ QuestionRepository│ AttemptRepo   │ InterviewRepo    │
├────────────────────────────────────────────────────────────────────────┤
│                           MySQL Database                               │
│  users | students | companies | jobs | applications | tests | attempts │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 🗄️ Relational Database Schema

```mermaid
erDiagram
    USERS ||--o| STUDENTS : "has profile"
    USERS ||--o| COMPANIES : "manages"
    COMPANIES ||--o{ JOBS : "posts"
    STUDENTS ||--o{ APPLICATIONS : "submits"
    JOBS ||--o{ APPLICATIONS : "receives"
    JOBS ||--o{ TEST_ASSESSMENTS : "has"
    TEST_ASSESSMENTS ||--o{ TEST_QUESTIONS : "contains"
    STUDENTS ||--o{ TEST_ATTEMPTS : "takes"
    TEST_ASSESSMENTS ||--o{ TEST_ATTEMPTS : "evaluates"
    APPLICATIONS ||--o{ INTERVIEWS : "schedules"

    USERS {
        bigint id PK
        varchar email UK
        varchar password
        varchar name
        varchar role
        varchar phone
    }
    STUDENTS {
        bigint id PK
        bigint user_id FK
        varchar roll_number UK
        varchar branch
        double cgpa
        double tenth_percentage
        double twelfth_percentage
        int graduation_year
        text skills
        varchar placement_status
        double package_lpa
        varchar selected_company
    }
    COMPANIES {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar industry
        varchar location
        varchar website
        varchar recruiter_email
    }
    JOBS {
        bigint id PK
        bigint company_id FK
        varchar title
        varchar job_type
        double salary
        double minimum_cgpa
        text eligible_branches
        text required_skills
        date application_deadline
        boolean active
    }
    APPLICATIONS {
        bigint id PK
        bigint student_id FK
        bigint job_id FK
        varchar status
        double match_score
        boolean is_eligible
        date applied_date
    }
    INTERVIEWS {
        bigint id PK
        bigint application_id FK
        varchar round_name
        date interview_date
        time interview_time
        varchar mode
        varchar meeting_link_or_venue
        varchar status
        varchar result
    }
```

---

## 🔑 Demo User Accounts

The database comes pre-seeded with sample data across all roles:

| Role | Name | Email | Password | Details |
|---|---|---|---|---|
| **Placement Admin (TPO)** | Dr. Rajesh Verma | `admin@placement.edu` | `admin123` | Full administrative & analytics access |
| **Recruiter (Google)** | Sundar V. | `google.recruiter@google.com` | `recruiter123` | Backend SDE & Cloud roles |
| **Recruiter (Microsoft)** | Satya N. | `microsoft.recruiter@microsoft.com` | `recruiter123` | Frontend UI/UX role |
| **Recruiter (TCS)** | Rajesh G. | `tcs.recruiter@tcs.com` | `recruiter123` | Associate Software Engineer role |
| **Student** | Priya Patel | `priya.patel@student.edu` | `student123` | IT branch, 8.6 CGPA, Java/Spring Boot/AWS |
| **Student** | Arjun Sharma | `arjun.sharma@student.edu` | `student123` | CS branch, 9.2 CGPA, Placed at Google (24.5 LPA) |
| **Student** | Sneha Reddy | `sneha.reddy@student.edu` | `student123` | CS branch, 8.9 CGPA, Placed at Microsoft (21 LPA) |
| **Student** | Rohit Verma | `rohit.verma@student.edu` | `student123` | ECE branch, 7.4 CGPA, Embedded C/Linux |
| **Student** | Vikram Singh | `vikram.singh@student.edu` | `student123` | ME branch, 6.8 CGPA, CAD/Python |
| **Student** | Ananya Iyer | `ananya.iyer@student.edu` | `student123` | CS branch, 8.2 CGPA, Microservices/Java |

---

## 📡 RESTful API Documentation

### 1. Authentication (`/api/auth`)
- `POST /api/auth/login` — Authenticate user and return role token details.
- `POST /api/auth/register` — Register student or recruiter account with role-specific profile records.
- `GET /api/auth/profile/{userId}` — Retrieve authenticated profile.

### 2. Jobs (`/api/jobs`)
- `GET /api/jobs` — Retrieve active job listings (supports `?search=query` and `?activeOnly=true`).
- `GET /api/jobs/{id}` — Job details with company metadata.
- `GET /api/jobs/recruiter/{email}` — Retrieve jobs posted by a specific recruiter.
- `GET /api/jobs/{id}/ranked-applicants` — Intelligent applicant leaderboard sorted by match score %.
- `POST /api/jobs` — Post a new job posting.
- `PUT /api/jobs/{id}` — Update job details.
- `DELETE /api/jobs/{id}` — Soft delete or remove job.

### 3. Students & Eligibility (`/api/students` & `/api/eligibility`)
- `GET /api/students` — Retrieve student directory with optional `?branch=` and `?status=` filters.
- `GET /api/students/{id}` — Fetch student profile by ID.
- `GET /api/students/{id}/recommendations` — Fetch personalized job recommendations ranked by match score.
- `PUT /api/students/{id}` — Update student profile, CGPA, and skill list.
- `GET /api/eligibility/check?studentId={id}&jobId={id}` — Multi-criteria eligibility assessment (CGPA, branch, skills).
- `GET /api/eligibility/match?studentId={id}&jobId={id}` — Detailed skill match analysis (matched skills, missing skill gaps, match %).

### 4. Applications (`/api/applications`)
- `GET /api/applications` — List all applications.
- `GET /api/applications/student/{studentId}` — Track personal application statuses.
- `GET /api/applications/job/{jobId}` — View all applicants for a job posting.
- `POST /api/applications` — Submit application (automatically performs eligibility check and attaches match score).
- `PUT /api/applications/{id}/status` — Update candidate status (`APPLIED` → `SHORTLISTED` → `TEST_SCHEDULED` → `INTERVIEW_SCHEDULED` → `SELECTED` / `REJECTED`).

### 5. Assessments & Tests (`/api/tests`)
- `GET /api/tests` — List available technical assessments.
- `GET /api/tests/{id}` — Retrieve test details and question bank.
- `POST /api/tests/{id}/submit` — Submit MCQ responses; computes score, pass/fail status, and creates attempt record.
- `GET /api/tests/attempts/student/{studentId}` — Retrieve student test attempt history.

### 6. Interviews (`/api/interviews`)
- `GET /api/interviews/student/{studentId}` — View scheduled interviews for a student.
- `GET /api/interviews/recruiter/{email}` — View interviews scheduled by recruiter.
- `POST /api/interviews` — Schedule a new interview round (date, time, mode, meeting link / venue, round name).
- `PUT /api/interviews/{id}/result` — Record interview evaluation outcome (`SELECTED`, `REJECTED`, `NEXT_ROUND_RECOMMENDED`).

### 7. Placement Admin Analytics (`/api/admin`)
- `GET /api/admin/stats` — High-level KPI statistics (placement rate, avg/max package, branch distribution, pipeline counts).
- `POST /api/admin/reseed` — Reset and repopulate database with fresh sample data.

---

## 🏃‍♂️ How to Run the Application

### Prerequisites
- **Java Development Kit (JDK)**: Version 17+ (Java 24 verified)
- **MySQL Server**: Running on `localhost:3306` with database `placement_db`

### 1. Database Configuration
Ensure MySQL has the database created:
```sql
CREATE DATABASE IF NOT EXISTS placement_db;
```
Configure your credentials in `src/main/resources/application.properties` if different:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/placement_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YourPassword
```

### 2. Build and Run
Using the included Maven wrapper:
```bash
# Compile and package
./mvnw.cmd clean package -DskipTests

# Run the executable jar
java -jar target/placement-system-1.0.0.jar
```
Or directly via Maven:
```bash
./mvnw.cmd spring-boot:run
```

### 3. Open in Browser
Visit:
```
http://localhost:8080
```
- Click **"Sign In"** and use the **Demo Quick-Fill Buttons** (Student, Recruiter, Admin) to explore any role with one click!

---

## 🧪 Automated Tests
Run unit tests verifying the Eligibility and Matching algorithms:
```bash
./mvnw.cmd test
```
- `EligibilityServiceTest`: Tests CGPA boundaries, branch filtering, wildcard `"All Branches"`, and skill matching thresholds.
- `JobMatchingServiceTest`: Tests token normalization, match percentage calculations, skill gap identification, and sorting order.
