# Assignment 6 — Spring Core, Spring Boot, and REST

A layered **Spring Boot 3.3.5** RESTful service (`student-rest-service`) for managing student records with Spring Data JPA (H2), Bean Validation (`@Valid`), centralized `@ControllerAdvice` exception handling, and OpenAPI 3 documentation (`springdoc-openapi`).

## Requirements Covered

1. **Spring Boot REST Service**: Manages student records under `/api/v1/students` with Spring Boot + Spring Web + Spring Data JPA + H2.
2. **Strict Layer Separation**:
   - `controller/` (`StudentController`) — HTTP routing, `@Valid` binding, status codes, OpenAPI annotations
   - `service/` (`StudentService`) — transactional business logic, duplicate email check, entity/DTO mapping
   - `repository/` (`StudentRepository`) — Spring Data JPA persistence (`JpaRepository<Student, Long>`)
   - `entity/` (`Student`) — JPA entity mapped to `students` table with lifecycle timestamps
   - `dto/` (`CreateStudentRequest`, `UpdateStudentRequest`, `PatchStudentRequest`, `StudentResponse`, `ApiErrorResponse`) — strict API contract separation
3. **HTTP Methods (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`)**:
   - `GET /api/v1/students` (optional `?department=` filter) & `GET /api/v1/students/{id}`
   - `POST /api/v1/students` (`201 Created` + `Location` header)
   - `PUT /api/v1/students/{id}` (full replacement)
   - `PATCH /api/v1/students/{id}` (partial update)
   - `DELETE /api/v1/students/{id}` (`204 No Content`)
4. **Bean Validation (`@Valid`)**: Validates names, emails (`@Email`), department length, marks (`0..100`), and GPA (`0.0..10.0`).
5. **Centralized Error Handling (`@ControllerAdvice`)**: [GlobalExceptionHandler.java](src/main/java/com/hcl/assignment6/exception/GlobalExceptionHandler.java) converts validation failures (`400`), missing students (`404`), duplicate emails (`409`), and malformed JSON (`400`) into `ApiErrorResponse`.
6. **OpenAPI Documentation**: Exposed via `springdoc-openapi` at `/v3/api-docs` and `/swagger-ui.html`, with the generated spec captured in [openapi.json](openapi.json).

## Files

- [pom.xml](pom.xml) — Spring Boot 3.3.5, Web, JPA, Validation, H2, and `springdoc-openapi-starter-webmvc-ui:2.6.0`
- [StudentRestApplication.java](src/main/java/com/hcl/assignment6/StudentRestApplication.java) — application entry point
- [StudentController.java](src/main/java/com/hcl/assignment6/controller/StudentController.java) — REST endpoints + OpenAPI annotations
- [StudentService.java](src/main/java/com/hcl/assignment6/service/StudentService.java) — transactional service layer
- [StudentRepository.java](src/main/java/com/hcl/assignment6/repository/StudentRepository.java) — JPA repository
- [Student.java](src/main/java/com/hcl/assignment6/entity/Student.java) — JPA entity
- [GlobalExceptionHandler.java](src/main/java/com/hcl/assignment6/exception/GlobalExceptionHandler.java) — `@ControllerAdvice` error handler
- [StudentControllerIntegrationTest.java](src/test/java/com/hcl/assignment6/StudentControllerIntegrationTest.java) — 4 `@SpringBootTest` MockMvc integration tests
- [ARCHITECTURE.md](ARCHITECTURE.md) — short architecture & OpenAPI endpoint reference
- [openapi.json](openapi.json) — generated OpenAPI 3.0.1 specification
- [sample-output.txt](sample-output.txt) & [sample-output.png](sample-output.png) — live REST & test evidence

## How to Run & Test

```bash
cd Assignment-6-Spring-Boot-REST
mvn test
mvn spring-boot:run
# OpenAPI JSON: http://localhost:8096/v3/api-docs
# Swagger UI:   http://localhost:8096/swagger-ui.html
```
