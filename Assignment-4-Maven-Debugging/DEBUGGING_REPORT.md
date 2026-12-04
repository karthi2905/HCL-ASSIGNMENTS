# Assignment 4 — Maven, IDE, and Debugging Report

## 1. Assignment & Student Details

- **Assignment Number:** Assignment 4 — Maven, IDE, and Debugging
- **Student / Repository Owner:** Karthikeyan (`karthi2905` — HCL Training)
- **Project Artifact:** `com.hcl.assignment4:order-invoice-app:1.0.0`
- **Build & Runtime Tooling:** Apache Maven `3.9.11`, Eclipse Temurin JDK `21.0.12.1`, `jdb 21.0`, JUnit `5.10.3`

---

## 2. Problem Statement

Build a standard Maven Java application (`order-invoice-app`) with an external dependency, verify the `compile`, `test`, and `package` lifecycle phases, identify and fix a logical defect using debugger breakpoints and variable inspection, and analyze a Java stack trace to determine exception type, source location, and next debugging steps.

---

## 3. Approach & Implementation

- **Standard Maven Layout**: Organized sources under `src/main/java/com/hcl/assignment4` (`OrderItem`, `InvoiceSummary`, `InvoiceService`, `OrderApp`) and unit tests under `src/test/java/com/hcl/assignment4` (`InvoiceServiceTest`).
- **External Dependency Justification (`com.google.code.gson:gson:2.9.0`)**:
  - **Why it is required:** The Java SE standard library does not provide built-in JSON parsing or serialization APIs. `InvoiceService` requires `Gson` (`GsonBuilder().setPrettyPrinting().create()`) to parse raw JSON item arrays (`parseOrderItems`) and export `InvoiceSummary` objects as formatted JSON (`toJson` / `fromJson`).
  - `org.junit.jupiter:junit-jupiter:5.10.3` (`test` scope) powers automated unit verification during `mvn test`.
- **Maven Lifecycle Verification** (captured in [sample-output.txt](sample-output.txt)):
  - `mvn clean compile`: Compiled 4 main source files with `--release 21` (`BUILD SUCCESS`, `1.404 s`).
  - `mvn test`: Executed `InvoiceServiceTest` — **6 tests run, 0 failures, 0 errors, 0 skipped** (`BUILD SUCCESS`, `2.765 s`).
  - `mvn package`: Re-ran tests and packaged `target/order-invoice-app-1.0.0.jar` with `Main-Class: com.hcl.assignment4.OrderApp` (`BUILD SUCCESS`, `2.554 s`).

---

## 4. Logical Defect Diagnosis via Breakpoints & Variable Inspection

### Defect Description
In `InvoiceService.calculateDiscountedTotalBuggy(List<OrderItem> items, int discountPercent)`, applying a `15%` discount to a `2000.00` subtotal returned `2000.00` instead of `1700.00`:

```java
double discountAmount = subtotal * (discountPercent / 100);
```

### Breakpoint & Variable Inspection (`jdb`)
Breakpoints were placed right before the return statement in both the defective method (`InvoiceService:39`) and the corrected method (`InvoiceService:50`), and local variables were inspected via `locals`:

```text
Breakpoint hit: "thread=main", com.hcl.assignment4.InvoiceService.calculateDiscountedTotalBuggy(), line=39 bci=19
Method arguments:
items = instance of java.util.ArrayList(id=962)
discountPercent = 15
Local variables:
subtotal = 2000.0
discountAmount = 0.0
```

Because both `discountPercent` (`int`) and `100` (`int`) are integers, `15 / 100` evaluated using Java integer division to `0`, making `discountAmount = 0.0`.

### Correction & Verification
Changing the divisor literal to `100.0` forces floating-point division:

```java
double discountAmount = subtotal * (discountPercent / 100.0);
```

Re-running at breakpoint `InvoiceService:50` confirmed the corrected runtime state:

```text
Breakpoint hit: "thread=main", com.hcl.assignment4.InvoiceService.calculateDiscountedTotal(), line=50 bci=20
Method arguments:
items = instance of java.util.ArrayList(id=962)
discountPercent = 15
Local variables:
subtotal = 2000.0
discountAmount = 300.0
```

`InvoiceServiceTest#appliesPercentageDiscountAccuratelyAfterFix` verifies `15%` (`1700.0`), `0%` (`2000.0`), and `100%` (`0.0`).

---

## 5. Stack Trace Inspection

### Captured Stack Trace
Invoking `service.createInvoice("ORD-4002", null, items, 15)` produced:

```text
java.lang.NullPointerException: Cannot invoke "String.trim()" because "customerName" is null
	at com.hcl.assignment4.InvoiceService.formatCustomerHeader(InvoiceService.java:67)
	at com.hcl.assignment4.InvoiceService.createInvoice(InvoiceService.java:58)
	at com.hcl.assignment4.OrderApp.main(OrderApp.java:41)
```

### Analysis
1. **Exception Type:** `java.lang.NullPointerException` (helpful NPE detail from JEP 358 confirms `customerName` is `null` when `.trim()` is invoked).
2. **Likely Source:** `OrderApp.main` ([OrderApp.java:41](src/main/java/com/hcl/assignment4/OrderApp.java#L41)) passed `null` as `customerName` into `InvoiceService.createInvoice` ([InvoiceService.java:58](src/main/java/com/hcl/assignment4/InvoiceService.java#L58)), which forwarded it unvalidated to `InvoiceService.formatCustomerHeader` ([InvoiceService.java:67](src/main/java/com/hcl/assignment4/InvoiceService.java#L67)) where `customerName.trim()` dereferenced `null`.
3. **Next Debugging Step:**
   - Set a breakpoint at `InvoiceService.java:54` (`createInvoice` entry) or `OrderApp.java:41` to inspect the upstream caller's `customerName` variable before it reaches `formatCustomerHeader`.
   - Remediate by adding fail-fast precondition validation (`Objects.requireNonNull` / blank check throwing `IllegalArgumentException`) at the boundary of `createInvoice` and `formatCustomerHeader`.

---

## 6. Learning Reflection

- **Maven Lifecycle & Dependencies:** Using Maven's standard layout and `pom.xml` makes external libraries like `Gson` reproducible across any machine and ties compilation, JUnit 5 testing, and JAR packaging into consistent commands (`compile`, `test`, `package`).
- **Debugger Inspection vs. Guesswork:** Stepping into `jdb` breakpoints immediately exposed `discountAmount = 0.0` despite `subtotal = 2000.0` and `discountPercent = 15`, turning a subtle type-promotion bug into an unmistakable runtime observation.
- **Reading Stack Traces Top-to-Bottom:** The top frame pinpoints the exact dereference (`InvoiceService.java:67`), while the lower frames (`InvoiceService.java:58` $\leftarrow$ `OrderApp.java:41`) reveal where the invalid `null` originated so validation can be placed at the true boundary.
