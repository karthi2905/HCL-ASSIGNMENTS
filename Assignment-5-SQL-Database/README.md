# Assignment 5 — SQL and Database

Relational database design, SQL querying, aggregation reporting, and transaction management (`COMMIT` & `ROLLBACK`) built around `Student`, `Course`, and `Enrollment` tables.

## Requirements Covered

1. **Schema with PKs & FKs**: Designed `Student` (`student_id` PK), `Course` (`course_id` PK), and `Enrollment` (`enrollment_id` PK, `student_id` FK, `course_id` FK, unique `(student_id, course_id)`).
2. **Seed Records**: Inserted **12** `Student` records (`101`–`112`) and **6** `Course` records (`CS301`, `CS302`, `IT204`, `EC201`, `ME105`, `CS410`) plus **16** initial `Enrollment` records.
3. **Filtering (`WHERE`, `IN`, `BETWEEN`, `LIKE`)**: Queries filtering by department (`IN`), GPA range (`BETWEEN`), and student name patterns (`LIKE`).
4. **Joins (`INNER JOIN`, `LEFT JOIN`)**: Displays enrolled student-course pairs (`INNER JOIN`) and all students including unenrolled `Kiran Das` (`LEFT JOIN` with `NULL` course columns).
5. **Course-Wise Report (`GROUP BY`, `HAVING`, `COUNT`, `AVG`)**: Aggregates enrolled student count and average score per course (`HAVING COUNT >= 3 AND AVG >= 80.00`).
6. **Transactions (`COMMIT` & `ROLLBACK`)**: Demonstrates persisting a new enrollment + GPA update with `COMMIT` and reverting an erroneous GPA reset + enrollment deletion with `ROLLBACK`.

## Files

- [sql/assignment5_sql_database.sql](sql/assignment5_sql_database.sql) — complete DDL, inserts, queries, aggregations, and transaction blocks
- [src/main/java/com/hcl/assignment5/SqlLabRunner.java](src/main/java/com/hcl/assignment5/SqlLabRunner.java) — executes the SQL script in an H2 test database and prints query outputs
- [pom.xml](pom.xml) — Maven build configuration using H2 `2.3.232`
- [SCHEMA_DIAGRAM.md](SCHEMA_DIAGRAM.md) — Mermaid `erDiagram` and ASCII schema diagram
- [EXPLANATION.md](EXPLANATION.md) — explanations of normalization and transaction behavior (`COMMIT` / `ROLLBACK`)
- [sample-output.txt](sample-output.txt) — captured query outputs
- [sample-output.png](sample-output.png) — terminal screenshot of query outputs

## How to Run

```bash
cd Assignment-5-SQL-Database
mvn -q compile exec:java
```
