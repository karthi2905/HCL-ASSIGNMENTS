# Assignment 1 — Functional Interfaces Explained

This document provides a concise overview of the `Student` record, collection setup, and functional interfaces used in `StudentAnalyticsApp.java` and `Student.java`.

---

## 1. Data Model & Collection (`record` and `List.of`)

- **`record Student(int id, String name, int marks)`** (Java 16): Replaces verbose POJO boilerplate (private final fields, constructor, getters, `equals`, `hashCode`, and `toString`) with a concise immutable data carrier. A compact canonical constructor validates that `id > 0`, `name` is non-blank, and `marks` stays within `0..100`.
- **`List.of(...)`** (Java 9): Stores 12 `Student` records in an unmodifiable collection (satisfying the requirement of at least 10 students) so the dataset cannot be mutated accidentally during processing.

---

## 2. Core Functional Interfaces (`java.util.function`)

Functional interfaces define a single abstract method (SAM) and serve as target types for lambda expressions and method references:

| Interface | Signature | Role in `StudentAnalyticsApp` |
|---|---|---|
| **`Predicate<Student>`** | `boolean test(Student s)` | `hasPassed = student -> student.marks() >= PASS_MARK` evaluates whether a student scored `50` or above. |
| **`Function<Student, String>`** | `String apply(Student s)` | `toDisplayString` transforms each passing `Student` record into a human-readable display string (`ID`, `Name`, and `Marks`). |
| **`Consumer<String>`** | `void accept(String line)` | `printResult = System.out::println` performs the terminal side effect of printing each formatted string to standard output. |

---

## 3. Pipeline Composition

In `main`, the three functional interfaces are wired cleanly together:

1. `students.stream()` creates a sequential stream over the 12 `Student` records.
2. `.filter(hasPassed)` applies the `Predicate<Student>` to retain only the 9 students with marks `>= 50`.
3. `.map(toDisplayString)` applies the `Function<Student, String>` to convert each retained `Student` into a display string.
4. `.forEach(printResult)` applies the `Consumer<String>` to print every formatted line.

Separating *selection* (`Predicate`), *transformation* (`Function`), and *output* (`Consumer`) keeps each step single-purpose, declarative, and easy to reuse or test independently.
