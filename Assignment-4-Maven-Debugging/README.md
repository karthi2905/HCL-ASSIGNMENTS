# Assignment 4 — Maven, IDE, and Debugging

A standard Java 21 Maven project (`order-invoice-app`) demonstrating dependency management with Google **Gson**, running Maven `compile`/`test`/`package` lifecycle phases, diagnosing a logical defect via breakpoints and variable inspection, and analyzing a runtime stack trace.

## Requirements Covered

1. **Standard Maven Directory Structure**: Uses `pom.xml`, `src/main/java/com/hcl/assignment4/`, and `src/test/java/com/hcl/assignment4/`.
2. **External Dependency (`com.google.code.gson:gson:2.9.0`)**: Added in [pom.xml](pom.xml) for JSON serialization and deserialization of `OrderItem` lists and `InvoiceSummary` payloads, which Java SE does not include in the standard library. (Also includes `junit-jupiter:5.10.3` in `test` scope for JUnit 5 tests.)
3. **Maven Lifecycle Phases**: Executed `mvn clean compile`, `mvn test` (6/6 tests passing), and `mvn package` (`target/order-invoice-app-1.0.0.jar`).
4. **Logical Defect & Breakpoint Debugging**: Demonstrated integer-division truncation (`discountPercent / 100`) in `calculateDiscountedTotalBuggy`, inspected `subtotal` and `discountAmount` at breakpoints (`InvoiceService:39` and `InvoiceService:50`), and documented the fix (`discountPercent / 100.0`).
5. **Stack Trace Inspection**: Reproduced a `NullPointerException` in `formatCustomerHeader` and documented the exception type, root source, and next debugging step.

## Files

- [pom.xml](pom.xml) — Maven configuration, `gson` (`2.9.0`), `junit-jupiter` (`5.10.3`), compiler, surefire, jar, and exec plugins
- [OrderItem.java](src/main/java/com/hcl/assignment4/OrderItem.java) — line item model with validation
- [InvoiceSummary.java](src/main/java/com/hcl/assignment4/InvoiceSummary.java) — computed invoice DTO for JSON export
- [InvoiceService.java](src/main/java/com/hcl/assignment4/InvoiceService.java) — subtotal/discount logic, `Gson` serialization, and diagnostic methods
- [OrderApp.java](src/main/java/com/hcl/assignment4/OrderApp.java) — console entry point demonstrating fixed vs. buggy output, JSON export, and stack trace sample
- [InvoiceServiceTest.java](src/test/java/com/hcl/assignment4/InvoiceServiceTest.java) — 6 JUnit 5 unit tests
- [DEBUGGING_REPORT.md](DEBUGGING_REPORT.md) — full submission report (problem statement, dependency rationale, debugging evidence, stack trace analysis, and reflection)
- [sample-output.txt](sample-output.txt) — captured output from `mvn clean compile`, `mvn test`, `mvn package`, `mvn -q exec:java`, and `jdb`

## How to Build, Test, and Run

```bash
cd Assignment-4-Maven-Debugging
mvn clean compile
mvn test
mvn package
mvn -q exec:java
```
