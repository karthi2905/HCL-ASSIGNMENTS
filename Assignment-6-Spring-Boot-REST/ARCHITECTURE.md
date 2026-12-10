# Assignment 6 — Architecture & API Documentation Summary

## 1. Layered Architecture & Spring Core DI

```text
HTTP Client / Swagger UI
          │
          ▼
[ StudentController ]       (@RestController, @Valid DTO binding, HTTP codes, OpenAPI)
          │  constructor DI
          ▼
[ StudentService ]          (@Service, @Transactional, business rules, DTO <-> Entity)
          │  constructor DI
          ▼
[ StudentRepository ]       (Spring Data JpaRepository<Student, Long>)
          │
          ▼
[ Student Entity / H2 DB ]  (@Entity @Table("students"), lifecycle @PrePersist/@PreUpdate)

Cross-cutting:
  [ GlobalExceptionHandler ] (@ControllerAdvice -> ApiErrorResponse JSON for 400/404/409/500)
```

### Responsibility Separation
- **Entity (`Student`)**: Encapsulates relational schema mapping and persistence timestamps (`createdAt`, `updatedAt`) without exposing database internals directly over HTTP.
- **DTOs (`CreateStudentRequest`, `UpdateStudentRequest`, `PatchStudentRequest`, `StudentResponse`, `ApiErrorResponse`)**: Separate external API contracts and Bean Validation rules (`@NotBlank`, `@Email`, `@Min`/`@Max`, `@DecimalMin`/`@DecimalMax`) from persistence models.
- **Repository (`StudentRepository`)**: Abstracts CRUD and derived queries (`findByEmailIgnoreCase`, `findByDepartmentIgnoreCaseOrderByIdAsc`).
- **Service (`StudentService`)**: Uses Spring Core constructor injection, enforces unique emails (`DuplicateEmailException`), handles partial updates cleanly (`PATCH`), and isolates transaction boundaries (`@Transactional`).
- **Controller (`StudentController`)**: Translates HTTP verbs (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) into service calls and sets `201 Created` `Location` headers.
- **Centralized Error Handling (`@ControllerAdvice`)**: `GlobalExceptionHandler` intercepts `MethodArgumentNotValidException` (`400` with `fieldErrors`), `StudentNotFoundException` (`404`), `DuplicateEmailException` (`409`), and unreadable payloads (`400`) consistently across all endpoints.

---

## 2. OpenAPI Endpoints (`/v3/api-docs`)

| Method | Path | Request Body | Success Status | Error Responses |
|---|---|---|---|---|
| `GET` | `/api/v1/students` | Query: `?department=` | `200 OK` (`List<StudentResponse>`) | — |
| `GET` | `/api/v1/students/{id}` | — | `200 OK` (`StudentResponse`) | `404 Not Found` |
| `POST` | `/api/v1/students` | `CreateStudentRequest` (`@Valid`) | `201 Created` (`Location` + body) | `400 Bad Request`, `409 Conflict` |
| `PUT` | `/api/v1/students/{id}` | `UpdateStudentRequest` (`@Valid`) | `200 OK` (`StudentResponse`) | `400`, `404`, `409` |
| `PATCH` | `/api/v1/students/{id}` | `PatchStudentRequest` (`@Valid`) | `200 OK` (`StudentResponse`) | `400`, `404`, `409` |
| `DELETE` | `/api/v1/students/{id}` | — | `204 No Content` | `404 Not Found` |
| `GET` | `/v3/api-docs` | — | `200 OK` (OpenAPI 3.0.1 JSON) | — |
