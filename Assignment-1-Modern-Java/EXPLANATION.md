# Assignment 1 — Functional Interfaces & Stream Operations Explained

This document provides a concise one-page overview of the Modern Java (Java 8–21) features, functional interfaces, and Stream API operations used in `StudentAnalyticsApp.java` and `Student.java`.

---

## 1. Data Model & Collection (`record` and `List.of`)

- **`record Student(int id, String name, int marks)`** (Java 16): Replaces verbose POJO boilerplate (private final fields, constructor, getters, `equals`, `hashCode`, and `toString`) with a concise immutable data carrier. A compact canonical constructor validates that `id > 0`, `name` is non-blank, and `marks` stays within `0..100`.
- **`List.of(...)`** (Java 9): Stores 12 `Student` records in an unmodifiable collection, guaranteeing the dataset cannot be mutated accidentally during stream processing.

---

## 2. Core Functional Interfaces (`java.util.function`)

Functional interfaces have a single abstract method (SAM) and serve as target types for lambda expressions and method references:

| Interface | Signature | Role in `StudentAnalyticsApp` |
|---|---|---|
| **`Predicate<Student>`** | `boolean test(Student s)` | `hasPassed = student -> student.marks() >= 50` evaluates whether a student meets the passing threshold and drives stream filtering. |
| **`Function<Student, String>`** | `String apply(Student s)` | `toDisplayString` transforms each `Student` record into a formatted summary line including their computed letter grade. |
| **`Consumer<String>`** | `void accept(String line)` | `printResult = System.out::println` performs the terminal side effect of printing each formatted string to standard output. |

By separating *selection* (`Predicate`), *transformation* (`Function`), and *output* (`Consumer`), the pipeline remains declarative, readable, and easy to reuse across operations (for example, `toDisplayString` is reused in both the pass-list pipeline and the `Optional` search formatter).

---

## 3. Stream API Pipelines (`java.util.stream`)

A Stream represents a sequence of elements supporting sequential or parallel aggregate operations without mutating the underlying `List`. Each pipeline consists of **zero or more lazy intermediate operations** followed by **one terminal operation** that triggers execution:

1. **Filtering & Printing Passed Students:**
   - `stream()` opens a stream over the student list.
   - `filter(hasPassed)` *(intermediate)* retains only students scoring `>= 50`.
   - `map(toDisplayString)` *(intermediate)* transforms each `Student` into a `String`.
   - `forEach(printResult)` *(terminal)* consumes every element using the `Consumer`.

2. **Aggregating Statistics:**
   - **`count()`** *(terminal)* after `filter(hasPassed)` returns the total number of passed students (`9`).
   - **`mapToInt(Student::marks)`** *(intermediate)* converts `Stream<Student>` into a primitive `IntStream`, avoiding boxing overhead (`Integer`) and unlocking numeric reductions:
     - **`max()`** *(terminal)* returns an `OptionalInt` containing the highest mark (`95`), safely unwrapped with `.orElse(0)`.
     - **`average()`** *(terminal)* returns an `OptionalDouble` containing the arithmetic mean (`67.17`), unwrapped with `.orElse(0.0)`.
   - **`max(Comparator.comparingInt(Student::marks))`** finds the `Student` record with the highest mark (`Harini Menon`) as an `Optional<Student>`.

3. **Building Report Rows:**
   - `map(...)` formats each student row, and **`collect(Collectors.joining("\n"))`** *(terminal)* joins all rows into a single multi-line string.

---

## 4. Safe Null Handling with `Optional<Student>`

`findStudentById(List<Student> students, int id)` filters the stream and calls **`findFirst()`**, returning `Optional<Student>` instead of `null`. Callers handle presence and absence explicitly without risking a `NullPointerException`:
- **`map(toDisplayString)`** transforms the value only if present.
- **`ifPresentOrElse(onPresent, onEmpty)`** executes distinct logic when ID `104` is found versus missing.
- **`orElse("No student found...")`** supplies a clean fallback message when searching for nonexistent ID `999`.

---

## 5. `switch` Expressions & Text Blocks (Java 14–15)

- **Arrow `switch` expression** in `mapMarksToGrade(int marks)` evaluates `marks / 10` directly into a grade (`"A+"`, `"A"`, `"B"`, `"C"`, `"D"`, `"F"`) with no fall-through bugs and compiler-checked exhaustiveness via `default`.
- **Text Block (`""" ... """`)** in `buildReport(...)` preserves multi-line layout naturally for the summary report header, KPI metrics, and student table, populated cleanly with `.formatted(...)`.
