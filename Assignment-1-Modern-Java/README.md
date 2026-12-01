# Assignment 1 — Modern Java (8–21)

A Modern Java console application demonstrating `record`, `Predicate`, `Function`, `Consumer`, Stream API pipelines, `Optional`, `switch` expressions, and Text Blocks.

## Requirements Covered

1. **`Student` Record & Collection**: Immutable `record Student(int id, String name, int marks)` with validation, storing 12 students in `List.of(...)`.
2. **Functional Interfaces**:
   - `Predicate<Student>` (`hasPassed`) filters students scoring `>= 50`.
   - `Function<Student, String>` (`toDisplayString`) converts each `Student` to a formatted string.
   - `Consumer<String>` (`printResult`) prints the output.
3. **Stream Pipelines**: Calculates total passed students (`filter` + `count`), highest mark (`mapToInt` + `max`), and average mark (`mapToInt` + `average`).
4. **Safe Search with `Optional`**: `findStudentById` returns `Optional<Student>`, demonstrated with both a matching ID (`104`) and a missing ID (`999`).
5. **Text-Block Report & `switch` Expression**: Maps marks to letter grades (`A+` through `F`) using an arrow `switch` expression and renders a structured summary report using a Java Text Block.

## Files

- [Student.java](src/com/hcl/assignment1/Student.java) — `Student` record with validation
- [StudentAnalyticsApp.java](src/com/hcl/assignment1/StudentAnalyticsApp.java) — main application, streams, `Optional`, `switch` expression, and text-block report
- [sample-output.txt](sample-output.txt) — captured program output
- [EXPLANATION.md](EXPLANATION.md) — one-page explanation of the functional interfaces and stream operations

## How to Compile and Run

Requires **JDK 21** (or newer):

```bash
cd Assignment-1-Modern-Java
javac --release 21 -d out src/com/hcl/assignment1/*.java
java -cp out com.hcl.assignment1.StudentAnalyticsApp
```
