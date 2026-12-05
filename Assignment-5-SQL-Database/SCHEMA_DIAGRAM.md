# Assignment 5 — Schema Diagram (`Student`, `Course`, `Enrollment`)

## Mermaid ER Diagram

```mermaid
erDiagram
    STUDENT {
        INT student_id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR department
        DECIMAL gpa
        INT enrolled_yr
    }

    COURSE {
        VARCHAR course_id PK
        VARCHAR course_title
        VARCHAR department
        INT credits
        DECIMAL fee
    }

    ENROLLMENT {
        INT enrollment_id PK
        INT student_id FK
        VARCHAR course_id FK
        DECIMAL score
        DATE enrolled_on
    }

    STUDENT ||--o{ ENROLLMENT : "enrolls_in"
    COURSE  ||--o{ ENROLLMENT : "has_enrolled"
```

## ASCII Schema Diagram

```text
+-----------------------+       +---------------------------+       +-----------------------+
|        STUDENT        |       |        ENROLLMENT         |       |        COURSE         |
+-----------------------+       +---------------------------+       +-----------------------+
| PK student_id         |1     N| PK enrollment_id          |N     1| PK course_id          |
|    full_name          +-------+ FK student_id             +-------+    course_title       |
| UK email              |       | FK course_id              |       |    department         |
|    department         |       |    score                  |       |    credits            |
|    gpa                |       |    enrolled_on            |       |    fee                |
|    enrolled_yr        |       | UK (student_id,course_id) |       +-----------------------+
+-----------------------+       +---------------------------+
```
