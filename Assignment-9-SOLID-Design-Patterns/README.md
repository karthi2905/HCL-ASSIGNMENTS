# Assignment 9 — SOLID Principles and Design Patterns

A Java 21 + Maven project demonstrating **Single Responsibility Principle (SRP)** refactoring, the **Strategy** pattern, **Constructor Injection (DIP)**, and concise implementations of **Factory**, **Adapter**, **Repository**, and **Builder** patterns, backed by JUnit 5 tests, class diagrams, and design rationale.

## Requirements Covered

1. **SRP Violation & Refactoring**: [`UserRegistrationManager.java`](src/main/java/com/hcl/assignment9/before/UserRegistrationManager.java) (monolithic validate + DB + email class) refactored into [`User.java`](src/main/java/com/hcl/assignment9/after/User.java), [`UserValidator.java`](src/main/java/com/hcl/assignment9/after/UserValidator.java), [`UserRepository.java`](src/main/java/com/hcl/assignment9/after/UserRepository.java) / [`InMemoryUserRepository.java`](src/main/java/com/hcl/assignment9/after/InMemoryUserRepository.java), [`EmailSender.java`](src/main/java/com/hcl/assignment9/after/EmailSender.java) / [`ConsoleEmailSender.java`](src/main/java/com/hcl/assignment9/after/ConsoleEmailSender.java), and [`UserRegistrationService.java`](src/main/java/com/hcl/assignment9/after/UserRegistrationService.java).
2. **Strategy Interface (3 Interchangeable Algorithms)**: [`DiscountStrategy.java`](src/main/java/com/hcl/assignment9/strategy/DiscountStrategy.java) with [`RegularDiscountStrategy`](src/main/java/com/hcl/assignment9/strategy/RegularDiscountStrategy.java) (0%), [`EarlyBirdDiscountStrategy`](src/main/java/com/hcl/assignment9/strategy/EarlyBirdDiscountStrategy.java) (10%), and [`ScholarshipDiscountStrategy`](src/main/java/com/hcl/assignment9/strategy/ScholarshipDiscountStrategy.java) (25%).
3. **Constructor Injection (DIP)**: Both [`UserRegistrationService`](src/main/java/com/hcl/assignment9/after/UserRegistrationService.java) and [`TuitionFeeService`](src/main/java/com/hcl/assignment9/strategy/TuitionFeeService.java) receive interfaces via constructor arguments and are tested with lightweight fakes/lambdas in [`SolidPatternsTest.java`](src/test/java/com/hcl/assignment9/SolidPatternsTest.java).
4. **Factory, Adapter, Repository & Builder Use Cases**: Documented in [`DESIGN_RATIONALE.md`](DESIGN_RATIONALE.md) and demonstrated via [`DiscountStrategyFactory.java`](src/main/java/com/hcl/assignment9/patterns/DiscountStrategyFactory.java), [`LegacySmtpAdapter.java`](src/main/java/com/hcl/assignment9/patterns/LegacySmtpAdapter.java), [`UserRepository.java`](src/main/java/com/hcl/assignment9/after/UserRepository.java), and [`EnrollmentReport.java`](src/main/java/com/hcl/assignment9/patterns/EnrollmentReport.java).
5. **Over-engineering / Unnecessary Patterns Rationale**: Explained with concrete trade-offs in [`DESIGN_RATIONALE.md`](DESIGN_RATIONALE.md).

## Files

- [DESIGN_RATIONALE.md](DESIGN_RATIONALE.md) — Mermaid class diagrams, SRP breakdown, pattern use cases, and anti-pattern rationale
- [class-diagrams.png](class-diagrams.png) — rendered visual overview of the refactored SRP and Strategy class diagrams
- [sample-output.txt](sample-output.txt) & [sample-output.png](sample-output.png) — program execution & JUnit 5 verification output
- [pom.xml](pom.xml) — Maven build targeting Java 21 with JUnit 5.11.3

## How to Run & Test

```bash
cd Assignment-9-SOLID-Design-Patterns
mvn test
mvn package -DskipTests
java -jar target/solid-design-patterns-1.0.0.jar
```
