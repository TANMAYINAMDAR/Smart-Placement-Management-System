# Smart Placement Management System

A full-stack placement management platform designed to streamline campus recruitment by connecting students, recruiters, and placement administrators through a centralized system.

Built using **Java, Spring Boot, MySQL, REST APIs, and JavaScript**, the application supports job management, student applications, eligibility screening, skill matching, and recruitment workflows.

## Key Features

### Student Portal
- Student registration and authentication.
- Student profile management.
- Browse available job opportunities.
- Apply for jobs.
- Automated eligibility screening.
- Skill matching and compatibility scores.
- Track application status.

### Recruiter Portal
- Recruiter authentication.
- Manage company and job information.
- View applications for job postings.
- Evaluate candidate applications.
- Update application statuses.
- Access ranked applicant information.

### Placement Administrator
- Administrative access to placement operations.
- Manage placement-related information.
- View placement analytics and statistics.
- Monitor recruitment activities.

### Automated Screening and Matching
- CGPA-based eligibility evaluation.
- Department and branch eligibility checks.
- Technical skill matching.
- Identification of missing skills.
- Candidate compatibility scoring.

### Authentication and Security
- JWT-based authentication.
- Role-based authorization for students, recruiters, and administrators.
- Password hashing using BCrypt.
- Protected REST API endpoints.
- Ownership checks for student applications.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| Backend Architecture | Spring MVC, Spring Data JPA |
| Database | MySQL 8 |
| ORM | Hibernate |
| API | REST APIs |
| Authentication | Spring Security, JWT |
| Password Security | BCrypt |
| Frontend | HTML5, CSS3, JavaScript |
| Build Tool | Apache Maven |
| Development Environment | IntelliJ IDEA |

## System Architecture

The application follows a layered architecture:

```text
             Frontend
        HTML / CSS / JavaScript
                  |
                  v
           REST API Layer
             Controllers
                  |
                  v
            Service Layer
       Business Logic and Validation
                  |
                  v
          Repository Layer
           Spring Data JPA
                  |
                  v
             MySQL DB
```

### Main Backend Packages

```text
com.placement
|
|-- config
|-- controller
|-- dto
|-- exception
|-- model
|-- repository
|-- security
|-- service
```

## Database

The application uses MySQL with relational entities including:

- Users
- Students
- Companies
- Jobs
- Applications
- Tests
- Test Questions
- Test Attempts
- Interviews

The application uses Spring Data JPA and Hibernate for database operations.

Sample data is initialized through the application's data initializer.

## Getting Started

### Prerequisites

Install the following:

- JDK 17 or later
- MySQL Server 8 or compatible version
- IntelliJ IDEA or another Java IDE
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/TANMAYINAMDAR/Smart-Placement-Management-System.git

cd Smart-Placement-Management-System
```

### 2. Create the Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE placement_db;
```

### 3. Configure Environment Variables

The application expects the following environment variables:

| Variable | Description |
|---|---|
| DB_PASSWORD | MySQL database password |
| JWT_SECRET | Secret key used for signing JWT tokens |

Set these variables in your IDE run configuration or terminal.

Do not commit actual credentials or JWT secrets to GitHub.

### 4. Run the Application

On Windows PowerShell, configure your environment variables:

```powershell
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:JWT_SECRET="YOUR_RANDOM_SECRET_AT_LEAST_32_CHARACTERS"
```

Run the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, run the main application class:

`SmartPlacementManagementSystemApplication.java`

### 5. Access the Application

Open your browser:

```text
http://localhost:8080
```

The backend REST API runs on port 8080.

## API Overview

The application exposes REST endpoints for the following modules:

| Module | Base Endpoint |
|---|---|
| Authentication | `/api/auth` |
| Students | `/api/students` |
| Companies | `/api/companies` |
| Jobs | `/api/jobs` |
| Applications | `/api/applications` |
| Eligibility | `/api/eligibility` |
| Tests | `/api/tests` |
| Interviews | `/api/interviews` |
| Administration | `/api/admin` |

Example application endpoints:

```text
POST   /api/auth/login
POST   /api/auth/register

GET    /api/jobs
GET    /api/jobs/{id}
POST   /api/jobs

POST   /api/applications/apply
GET    /api/applications/student/{studentId}
GET    /api/applications/job/{jobId}
PUT    /api/applications/{id}/status
```

Protected endpoints require a valid JWT in the Authorization header:

```text
Authorization: Bearer <your-jwt-token>
```

## Project Status

The application has a working Spring Boot backend, MySQL integration, JWT authentication, role-based authorization, and application ownership checks.

Postman testing has verified student application submission and protection against accessing another student's applications. Further recruiter and administrator security testing is planned.

## Future Enhancements

- Complete recruiter ownership testing.
- Expand automated unit and integration tests.
- Improve API documentation with Swagger/OpenAPI.
- Add deployment support.
- Enhance frontend dashboards and reporting.

## Author

**Tanmay Inamdar**

GitHub: [TANMAYINAMDAR](https://github.com/TANMAYINAMDAR)

Project Repository: [Smart Placement Management System](https://github.com/TANMAYINAMDAR/Smart-Placement-Management-System)
