# Student Record Application

A Java/Maven student record management console application created for **Assignment 3 — Git Fundamentals and Collaboration**.

## Features

- Immutable `Student` record (`id`, `name`, `department`, `marks`) with validation
- Roster listing of enrolled students
- Honors list filtering (`marks >= 80`) and ID lookup (implemented on `feature/honors-filter`)

## Build & Run

```bash
mvn compile exec:java
```

## Contributing

1. Create a dedicated feature branch from `main`.
2. Verify `mvn compile` passes before committing.
3. Open a pull request or merge cleanly after resolving any conflicts.
