# Assignment 1 — Student Filtering & Functional Interfaces

A Java console application demonstrating the `Student` record, storing a collection of students, and processing them with `Predicate`, `Function`, and `Consumer`.

## Requirements Covered

1. **`Student` Record & Collection**: Immutable `record Student(int id, String name, int marks)` with validation, storing 12 students in `List.of(...)`.
2. **Functional Interfaces (`java.util.function`)**:
   - `Predicate<Student>` (`hasPassed`) filters students who scored `50` or above.
   - `Function<Student, String>` (`toDisplayString`) converts each `Student` into a formatted display string.
   - `Consumer<String>` (`printResult`) prints each formatted result.

## Files

- [Student.java](src/com/hcl/assignment1/Student.java) — `Student` record with validation
- [StudentAnalyticsApp.java](src/com/hcl/assignment1/StudentAnalyticsApp.java) — collection setup and `Predicate` / `Function` / `Consumer` pipeline
- [sample-output.txt](sample-output.txt) — captured program output
- [EXPLANATION.md](EXPLANATION.md) — concise explanation of the record, collection, and functional interfaces used

## How to Compile and Run

Requires **JDK 21** (or newer):

```bash
cd Assignment-1-Modern-Java
javac --release 21 -d out src/com/hcl/assignment1/*.java
java -cp out com.hcl.assignment1.StudentAnalyticsApp
```
