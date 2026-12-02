# Assignment 2 — Modern Java (8–21)

A Modern Java console application demonstrating Stream API aggregation pipelines, `Optional` for null-safe student lookup, arrow `switch` expressions for grade mapping, and Java Text Blocks for structured reporting.

## Requirements Covered

1. **Stream Pipelines**: Calculates the number of passed students (`filter` + `count`), highest mark (`mapToInt` + `max`), and average mark (`mapToInt` + `average`).
2. **Safe Search with `Optional`**: `findStudentById` returns `Optional<Student>`, safely handling both a matching ID (`104`) and a missing ID (`999`) via `map`, `ifPresentOrElse`, and `orElse`.
3. **Text-Block Report & `switch` Expression**: Maps marks to letter grades (`A+` through `F`) using an arrow `switch` expression and renders a formatted summary report using a Java Text Block.

## Files

- [Student.java](src/com/hcl/assignment2/Student.java) — `Student` record with validation
- [StudentAnalyticsApp.java](src/com/hcl/assignment2/StudentAnalyticsApp.java) — Stream pipelines, `Optional` search, `switch` expression grade mapper, and Text Block report
- [sample-output.txt](sample-output.txt) — captured program output
- [EXPLANATION.md](EXPLANATION.md) — one-page explanation of the functional interfaces and stream operations used

## How to Compile and Run

Requires **JDK 21** (or newer):

```bash
cd Assignment-2-Modern-Java
javac --release 21 -d out src/com/hcl/assignment2/*.java
java -cp out com.hcl.assignment2.StudentAnalyticsApp
```
