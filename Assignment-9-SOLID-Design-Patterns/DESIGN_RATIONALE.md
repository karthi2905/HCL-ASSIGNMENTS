# Assignment 9 — Design Rationale & Class Diagrams

## 1. Single Responsibility Principle (SRP) Violation & Refactoring

### What Was Wrong (`before/UserRegistrationManager.java`)
`UserRegistrationManager` violated **SRP** (and **DIP**) because it combined **three unrelated reasons to change** inside a single class:

1. **Input validation** — checking name length, email regex, and password policy.
2. **Database persistence** — normalizing emails, checking duplicates, and writing to an internal `HashMap`.
3. **Email delivery** — formatting the welcome message and dispatching it directly to stdout/SMTP.

Any change to password policy, database technology (e.g., migrating from `HashMap` to JDBC/JPA), or email provider (e.g., SMTP to SendGrid) forced edits to the same class, risking regressions across unrelated behavior and making unit testing impossible without triggering side effects.

### How It Was Refactored (`after/`)

| Class / Interface | Single Responsibility |
|---|---|
| `User` (record) | Immutable domain data carrier (`name`, `email`, `passwordHash`) |
| `UserValidator` | Validates registration input rules only |
| `UserRepository` / `InMemoryUserRepository` | Persistence abstraction and in-memory implementation |
| `EmailSender` / `ConsoleEmailSender` | Outbound notification abstraction and console transport |
| `UserRegistrationService` | Coordinates workflow using constructor-injected abstractions |

### Class Diagram — Before vs After

```mermaid
classDiagram
    class UserRegistrationManager_BEFORE {
        -Map~String,String~ database
        +registerUser(name, email, password) String
        +countUsers() int
        <<3 responsibilities: Validate + DB + Email>>
    }

    class UserRegistrationService {
        -UserValidator validator
        -UserRepository userRepository
        -EmailSender emailSender
        +UserRegistrationService(validator, userRepository, emailSender)
        +register(name, email, rawPassword) User
    }
    class UserValidator {
        +validate(name, email, password) void
    }
    class UserRepository {
        <<interface>>
        +existsByEmail(email) boolean
        +save(user) User
        +findByEmail(email) Optional~User~
        +count() int
    }
    class InMemoryUserRepository {
        -Map~String,User~ store
    }
    class EmailSender {
        <<interface>>
        +send(toEmail, subject, body) void
    }
    class ConsoleEmailSender
    class LegacySmtpAdapter {
        -LegacySmtpClient legacyClient
    }
    class LegacySmtpClient {
        +transmit(recipient, header, payload) void
    }

    UserRegistrationService --> UserValidator : delegates validation
    UserRegistrationService --> UserRepository : depends on abstraction
    UserRegistrationService --> EmailSender : depends on abstraction
    InMemoryUserRepository ..|> UserRepository
    ConsoleEmailSender ..|> EmailSender
    LegacySmtpAdapter ..|> EmailSender
    LegacySmtpAdapter --> LegacySmtpClient : wraps
```

## 2. Strategy Pattern & Constructor Injection (DIP + OCP)

```mermaid
classDiagram
    class TuitionFeeService {
        -DiscountStrategy discountStrategy
        +TuitionFeeService(discountStrategy)
        +calculateFinalFee(baseFee) double
        +activePolicy() String
    }
    class DiscountStrategy {
        <<interface>>
        +name() String
        +applyDiscount(baseFee) double
    }
    class RegularDiscountStrategy
    class EarlyBirdDiscountStrategy
    class ScholarshipDiscountStrategy
    class DiscountStrategyFactory {
        +create(tier) DiscountStrategy$
    }

    TuitionFeeService --> DiscountStrategy : constructor injected
    RegularDiscountStrategy ..|> DiscountStrategy
    EarlyBirdDiscountStrategy ..|> DiscountStrategy
    ScholarshipDiscountStrategy ..|> DiscountStrategy
    DiscountStrategyFactory ..> DiscountStrategy : creates
```

- **Why Strategy?** Tuition pricing rules change often (regular, early-bird, scholarship, festival, alumni). Encapsulating each calculation behind `DiscountStrategy` lets us add new policies without editing `TuitionFeeService` (**Open/Closed Principle**) and eliminates fragile `if/else` chains.
- **Why Constructor Injection?** Passing `UserRepository`, `EmailSender`, and `DiscountStrategy` into constructors guarantees services are always initialized in a valid state with immutable dependencies, exposes dependencies explicitly in the API, and allows tests to pass lightweight lambdas/fakes (`SolidPatternsTest`) without mocking frameworks or real SMTP/DB servers.

## 3. Appropriate Use Cases for Four Core Design Patterns

| Pattern | Category | Appropriate Use Case | How Shown in This Project |
|---|---|---|---|
| **Factory** | Creational | When object creation depends on runtime input/config (e.g., tier string, DB dialect, payment method) and you want to avoid duplicating `switch`/`new` blocks across callers. | `DiscountStrategyFactory.create(tier)` maps `"SCHOLARSHIP"`, `"EARLY_BIRD"`, `"REGULAR"` to the right `DiscountStrategy`. |
| **Adapter** | Structural | When integrating a third-party SDK or legacy class whose method signature does not match your application's interface, and you cannot/should not rewrite either side. | `LegacySmtpAdapter` adapts `LegacySmtpClient.transmit(...)` to our domain `EmailSender.send(...)`. |
| **Repository** | Architectural / Data | When services need collection-like access to domain aggregates (`save`, `findByEmail`, `existsByEmail`) decoupled from SQL, JPA, or in-memory storage details. | `UserRepository` decouples `UserRegistrationService` from `InMemoryUserRepository`, enabling easy swap to JDBC/JPA or test doubles. |
| **Builder** | Creational | When constructing an immutable object with many optional parameters (e.g., reports, HTTP requests, SQL queries) where telescoping constructors hurt readability and invite parameter-order bugs. | `EnrollmentReport.builder(name, dept)` sets optional `semester`, `tuitionFee`, `courses`, and `scholarshipNote` with validation in `build()`. |

## 4. Why Unnecessary Design Patterns Hurt Maintainability

Introducing a design pattern without a concrete design pressure (speculative generality, violating **YAGNI** and **KISS**) makes code harder to maintain for several reasons:

1. **Indirection & cognitive load:** Developers must jump through extra interfaces, factories, and wrappers just to trace a simple action that could have been a 10-line method.
2. **Boilerplate & churn:** Adding a single field or behavior change requires updating multiple files (interface, abstract base, implementation, factory, tests) instead of one place.
3. **Harder debugging:** Dynamic dispatch through unnecessary layers hides execution flow during stack-trace analysis and code reviews.
4. **Premature abstraction lock-in:** Guessing the wrong abstraction before real requirements emerge often creates awkward interfaces that are *harder* to change later than simple, concrete code.
5. **Onboarding friction:** New teammates spend time figuring out *why* a pattern exists, only to discover it solves a hypothetical problem that never occurred.

**Rule of thumb:** Start with clear, simple, well-named classes and functions. Refactor *toward* a pattern when you encounter real duplication, frequent axis of change, external API mismatch, or genuine testability pain.
