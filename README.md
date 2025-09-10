# LMS Scaffold (Spring Boot)

This is a minimal Learning Management System (LMS) scaffold to help you start your capstone project.

## Features included
- Spring Boot (web + data-jpa)
- H2 in-memory database (no external DB needed)
- Basic User and Course entities with REST CRUD endpoints
- Sample data loader
- Unit test stub
- Run-ready for IntelliJ IDEA

## How to run (IntelliJ)
1. Open IntelliJ -> File -> Open -> select the folder `lms_scaffold`.
2. IntelliJ will detect the Maven project. Wait for dependencies to download.
3. Run `LmsApplication` from `src/main/java/com/example/lms/LmsApplication.java`.
4. Server will start on port 8080. H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:lmsdb`)

## Useful endpoints
- `GET /api/users` - list users
- `POST /api/users` - create user (JSON body: `{ "name":"...", "email":"...", "role":"STUDENT" }`)
- `GET /api/courses` - list courses
- `POST /api/courses` - create course (JSON body: `{ "title":"...", "description":"..." }`)

## Next steps to make it special (suggestions)
- Add authentication (JWT) and roles (student/instructor/admin)
- Add frontend (React or Angular) with nice UI and dashboards
- Implement file uploads for course materials (use local storage or S3 later)
- Add enrollment entity linking users and courses
- Add assignments, quizzes, grading, notifications
- Add CI (GitHub Actions) and tests (Selenium/Cypress for E2E)
- Add containerization (Docker) for consistent environments

Good luck — use this scaffold as the starting point for your full project!
