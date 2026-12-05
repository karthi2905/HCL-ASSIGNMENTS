# Assignment 5 — Normalization & Transaction Behavior

## 1. Normalization Rationale (`Student`, `Course`, `Enrollment`)

Splitting student, course, and registration data into three separate tables eliminates insertion, update, and deletion anomalies while enforcing **1NF, 2NF, and 3NF** principles:

- **1NF (Atomic Values):** Each row in `Student`, `Course`, and `Enrollment` holds single atomic values rather than comma-separated course lists inside a student row.
- **2NF (No Partial Dependencies):** `Enrollment` resolves the many-to-many (`M:N`) relationship between `Student` and `Course` via foreign keys (`student_id`, `course_id`) plus a unique `(student_id, course_id)` constraint. Course attributes (`course_title`, `credits`, `fee`) live in `Course` rather than repeating on every enrollment row.
- **3NF (Single Source of Truth & Referential Integrity):**
  - Updating a course title or student email requires changing only **one row** in `Course` or `Student`.
  - A new course like `CS410` (`Cloud Native Systems`) can be inserted into `Course` before any student enrolls (no insertion anomaly).
  - Foreign keys (`fk_enrollment_student`, `fk_enrollment_course`) prevent orphan enrollments referencing non-existent students or courses.

---

## 2. Transaction Behavior (`COMMIT` and `ROLLBACK`)

A database transaction groups multiple SQL operations into a single **atomic** unit of work following **ACID** properties:

1. **`COMMIT` (Persisting Valid Multi-Step Changes):**
   - In section `6a`, enrolling student `111` (`Kiran Das`) into `CS410` (`INSERT INTO Enrollment`) and updating their GPA to `7.35` (`UPDATE Student`) occur inside one transaction (`START TRANSACTION ... COMMIT`).
   - Once `COMMIT` executes, both changes become permanent and immediately visible to subsequent `SELECT` queries.

2. **`ROLLBACK` (Reverting Failed or Unintended Changes):**
   - In section `6b`, an erroneous `UPDATE Student SET gpa = 0.00` and `DELETE FROM Enrollment WHERE enrollment_id = 1` for student `101` (`Aarav Sharma`) are executed inside `START TRANSACTION`.
   - Executing `ROLLBACK` discards every uncommitted change in that transaction, leaving `Aarav Sharma`'s GPA at `9.15` and both enrollment rows (`1` and `2`) completely intact.
