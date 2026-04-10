# Campus Express Backend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a Spring Boot + MySQL backend under `D:\AAA\campus-express-backend` that matches the existing Vue frontend API contract exactly, without changing fields, enums, permissions, or business flow.

**Architecture:** Use Spring Boot REST controllers with a thin service layer, MyBatis-Plus mappers for persistence, Druid for the MySQL datasource, and a simple token table plus interceptor for Bearer-token authentication. Seed the database with the same admin/demo users and demo business data shape as the frontend mock so the frontend can switch from mock to real backend with minimal behavior drift.

**Tech Stack:** Java 17, Spring Boot 2.6.x, MyBatis-Plus, Druid, Lombok, MySQL 8, JUnit 5, MockMvc

---

### Task 1: Project skeleton and runtime configuration

**Files:**
- Create: `pom.xml`
- Create: `src/main/resources/application.yml`
- Create: `src/main/resources/application-test.yml`
- Create: `src/main/java/com/example/campusexpress/CampusExpressBackendApplication.java`

- [ ] Write the failing bootstrap test for context startup against the test database.
- [ ] Run the test and verify startup fails because the application classes do not exist yet.
- [ ] Add the Spring Boot, MyBatis-Plus, Druid, MySQL, Lombok, and test dependencies plus the application bootstrap class.
- [ ] Add runtime config for `campus_express` and test config for `campus_express_test`.
- [ ] Re-run the bootstrap test until the context starts.

### Task 2: Shared infrastructure and persistence schema

**Files:**
- Create: `src/main/java/com/example/campusexpress/common/ApiResponse.java`
- Create: `src/main/java/com/example/campusexpress/common/BusinessException.java`
- Create: `src/main/java/com/example/campusexpress/common/GlobalExceptionHandler.java`
- Create: `src/main/java/com/example/campusexpress/common/IdGenerator.java`
- Create: `src/main/java/com/example/campusexpress/config/WebMvcConfig.java`
- Create: `src/main/java/com/example/campusexpress/config/AuthInterceptor.java`
- Create: `src/main/java/com/example/campusexpress/config/AuthContext.java`
- Create: `src/main/resources/schema.sql`
- Create: `src/main/resources/test-reset.sql`

- [ ] Write failing tests that expect unauthenticated protected endpoints to return the contract response shape with HTTP 401.
- [ ] Run the tests to verify they fail before the shared response and auth infrastructure exists.
- [ ] Implement unified response wrapping, business exceptions, auth context/interceptor, and SQL schema creation scripts.
- [ ] Re-run the targeted auth-failure tests and make them pass.

### Task 3: Core domain models, mappers, and seed data

**Files:**
- Create: `src/main/java/com/example/campusexpress/model/entity/*.java`
- Create: `src/main/java/com/example/campusexpress/model/dto/*.java`
- Create: `src/main/java/com/example/campusexpress/mapper/*.java`
- Create: `src/main/java/com/example/campusexpress/config/SeedDataRunner.java`

- [ ] Write failing tests that expect seeded admin/demo users, demo tasks, notifications, FAQs, and feedback issues to exist after startup.
- [ ] Run the tests to confirm the seed data is missing.
- [ ] Implement entities, DTOs, mapper interfaces, and a seed runner that inserts data only when the tables are empty.
- [ ] Re-run the seed-data tests and make them pass.

### Task 4: Auth and profile contract

**Files:**
- Create: `src/main/java/com/example/campusexpress/service/AuthService.java`
- Create: `src/main/java/com/example/campusexpress/controller/AuthController.java`
- Create: `src/main/java/com/example/campusexpress/controller/UserController.java`
- Create: `src/test/java/com/example/campusexpress/AuthApiTest.java`

- [ ] Write failing MockMvc tests for register, login, and profile including: reserved `admin`, duplicate username/email, disabled user login blocked, invalid token 401, and valid token profile success.
- [ ] Run only `AuthApiTest` and verify the failures are caused by missing auth endpoints.
- [ ] Implement auth token issuance and lookup plus current-user profile retrieval.
- [ ] Implement personal profile update with username/email uniqueness rules, optional password update, and task `publisherName` / `assigneeName` propagation.
- [ ] Re-run `AuthApiTest` until green.

### Task 5: Task lifecycle contract

**Files:**
- Create: `src/main/java/com/example/campusexpress/service/TaskService.java`
- Create: `src/main/java/com/example/campusexpress/controller/TaskController.java`
- Create: `src/test/java/com/example/campusexpress/TaskApiTest.java`

- [ ] Write failing MockMvc tests for list/detail/create/claim/complete/update/delete/force-complete.
- [ ] Cover the rule edges the frontend depends on: active-user requirement, cannot claim own task, only `open` tasks can be claimed, only assignee can complete, admin can update/delete/force-complete, normal user delete only on own `open` task.
- [ ] Run only `TaskApiTest` and verify red.
- [ ] Implement the task service and controller methods with exact field names and status transitions.
- [ ] Re-run `TaskApiTest` until green.

### Task 6: Admin user, stats, notifications, FAQ, and feedback contract

**Files:**
- Create: `src/main/java/com/example/campusexpress/service/AdminService.java`
- Create: `src/main/java/com/example/campusexpress/service/NotificationService.java`
- Create: `src/main/java/com/example/campusexpress/service/HelpService.java`
- Create: `src/main/java/com/example/campusexpress/controller/StatsController.java`
- Modify: `src/main/java/com/example/campusexpress/controller/UserController.java`
- Create: `src/main/java/com/example/campusexpress/controller/NotificationController.java`
- Create: `src/main/java/com/example/campusexpress/controller/HelpController.java`
- Create: `src/test/java/com/example/campusexpress/AdminAndHelpApiTest.java`

- [ ] Write failing tests for `/stats`, `/users`, `/users/:id/status`, `/notifications`, `/faqs`, `/feedback-issues`, and `/feedback-issues/:id/resolve`.
- [ ] Include the important rules: admin determined by `username === "admin"`, admin cannot be disabled, normal user feedback listing only returns own issues, resolve can add FAQ, and notification create/delete is admin-only.
- [ ] Run only `AdminAndHelpApiTest` and verify red.
- [ ] Implement the remaining controllers and services.
- [ ] Re-run `AdminAndHelpApiTest` until green.

### Task 7: Full verification and frontend handoff notes

**Files:**
- Modify: `README.md`

- [ ] Run the full Maven test suite.
- [ ] Start the backend locally against `campus_express` and smoke-check the major endpoints.
- [ ] Write concise startup and frontend `.env` instructions in `README.md`, including the existing `/api` base path and the need to set `VITE_USE_MOCK=false`.
- [ ] Re-run the relevant verification commands and confirm they stay green.
