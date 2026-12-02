# Assignment 2 — Functional Interfaces & Stream Operations Explained

This document provides a concise one-page explanation of the functional interfaces, Stream API pipelines, `Optional` handling, `switch` expressions, and Text Blocks used in `StudentAnalyticsApp.java`.

---

## 1. Functional Interfaces Used (`java.util.function` & `java.util`)

Stream operations and `Optional` transformations rely on single-abstract-method (SAM) functional interfaces implemented via lambdas and method references:

| Interface | Signature | Role in `StudentAnalyticsApp` |
|---|---|---|
| **`Predicate<Student>`** | `boolean test(Student s)` | `hasPassed = student -> student.marks() >= PASS_MARK` drives `.filter(...)` to select passing students; `findStudentById` uses `student -> student.id() == id`. |
| **`Function<Student, String>`** | `String apply(Student s)` | `toDisplayString` formats a `Student` with its computed grade; `buildReport` maps each `Student` into a formatted table row. |
| **`ToIntFunction<Student>`** | `int applyAsInt(Student s)` | `Student::marks` extracts primitive `int` marks inside `mapToInt(...)` and `Comparator.comparingInt(...)`, avoiding boxing overhead. |
| **`Consumer<String>`** | `void accept(String s)` | Passed to `Optional.ifPresentOrElse(...)` (`found -> System.out.println(...)`) to handle a successful search result. |
| **`Runnable`** | `void run()` | Passed as the empty-branch callback `() -> System.out.println(...)` to `Optional.ifPresentOrElse(...)` when no student is found. |

---

## 2. Stream API Pipelines (`java.util.stream`)

A Stream processes elements lazily through **intermediate operations** until a **terminal operation** triggers execution, without mutating the underlying `List.of(...)`:

1. **Count Passed Students:**
   - `students.stream().filter(hasPassed).count()`
   - `filter(hasPassed)` *(intermediate)* retains students with `marks >= 50`; `count()` *(terminal)* returns `9`.
2. **Highest Mark & Top Scorer:**
   - `students.stream().mapToInt(Student::marks).max().orElse(0)`
   - `mapToInt` *(intermediate)* produces a primitive `IntStream`; `max()` *(terminal)* returns `OptionalInt` (`95`), safely unwrapped via `.orElse(0)`.
   - `students.stream().max(Comparator.comparingInt(Student::marks))` finds the top-scoring `Student` record (`Harini Menon (95)`).
3. **Average Mark:**
   - `students.stream().mapToInt(Student::marks).average().orElse(0.0)`
   - `average()` *(terminal)* returns `OptionalDouble` (`67.17`), safely unwrapped via `.orElse(0.0)`.
4. **Report Row Aggregation:**
   - `students.stream().map(...).collect(Collectors.joining("\n"))`
   - `collect(Collectors.joining("\n"))` *(terminal)* joins every formatted student row into a single multi-line string.

---

## 3. Safe Search with `Optional<Student>`

`findStudentById(List<Student> students, int id)` filters the stream by ID and calls **`findFirst()`** *(short-circuiting terminal operation)*, returning `Optional<Student>` instead of `null`:

- **`map(toDisplayString)`** transforms the `Student` only when present.
- **`ifPresentOrElse(onPresent, onEmpty)`** handles ID `104` cleanly without explicit `null` checks.
- **`orElse("No student found with ID " + missingId)`** provides a safe fallback message for missing ID `999`.

---

## 4. `switch` Expression & Text Block (Java 14–15)

- **Arrow `switch` expression** in `mapMarksToGrade(int marks)` evaluates `marks / 10` directly into `"A+"`, `"A"`, `"B"`, `"C"`, `"D"`, or `"F"` with no fall-through bugs and compiler-verified exhaustiveness via `default`.
- **Text Block (`""" ... """`)** in `buildReport(...)` preserves multi-line alignment for the header, summary metrics, and student table, populated cleanly with `.formatted(...)`.
