# Assignment 7 — Code Coverage & Code Quality Report

## 1. Test Execution Summary (`mvn clean verify`)

| Test Suite | Type | Tests | Failures | Errors | Skipped |
|---|---|---:|---:|---:|---:|
| `GradeCalculatorTest` | JUnit 5 Unit + `@ParameterizedTest` (`0, 49, 50, 74, 75, 100`) | 15 | 0 | 0 | 0 |
| `StudentServiceMockitoTest` | JUnit 5 + Mockito (`@Mock`, `@Spy`, `@InjectMocks`) | 5 | 0 | 0 | 0 |
| `StudentControllerMockMvcTest` | `@SpringBootTest` + `@AutoConfigureMockMvc` (H2 JPA) | 3 | 0 | 0 | 0 |
| **Total** | | **23** | **0** | **0** | **0** |

Raw Surefire reports are archived in [`reports/`](./reports/).

---

## 2. JaCoCo Code Coverage Summary (`reports/jacoco-coverage.csv`)

| Class | Instructions Covered | Branches Covered | Lines Covered | Methods Covered |
|---|---:|---:|---:|---:|
| `GradeCalculator` | 166 / 166 (**100.0%**) | 43 / 44 (**97.7%**) | 41 / 41 (**100.0%**) | 5 / 5 (**100.0%**) |
| `GradeCalculator.GradeEvaluation` | 18 / 18 (**100.0%**) | — | 1 / 1 (**100.0%**) | 1 / 1 (**100.0%**) |
| `StudentService` | 141 / 146 (**96.6%**) | 8 / 8 (**100.0%**) | 34 / 34 (**100.0%**) | 7 / 7 (**100.0%**) |
| `StudentController` | 62 / 62 (**100.0%**) | — | 16 / 16 (**100.0%**) | 7 / 7 (**100.0%**) |
| `GlobalExceptionHandler` | 87 / 87 (**100.0%**) | — | 24 / 24 (**100.0%**) | 6 / 6 (**100.0%**) |
| `CreateStudentRequest`, `UpdateMarksRequest`, `StudentResponse` | 58 / 58 (**100.0%**) | — | 10 / 10 (**100.0%**) | 4 / 4 (**100.0%**) |
| `DuplicateEmailException`, `StudentNotFoundException` | 10 / 10 (**100.0%**) | — | 4 / 4 (**100.0%**) | 2 / 2 (**100.0%**) |
| `Student` (JPA entity) | 54 / 66 (**81.8%**) | — | 22 / 28 (**78.6%**) | 11 / 14 (**78.6%**) |
| `BackendTestingQualityApplication` (`main` runner) | 3 / 235 (1.3%) | 0 / 2 (0.0%) | 1 / 45 (2.2%) | 1 / 3 (33.3%) |
| **Domain + Service + Web + Exception Layers** | **605 / 622 (97.3%)** | **51 / 52 (98.1%)** | **151 / 157 (96.2%)** | **43 / 46 (93.5%)** |

---

## 3. What Code Coverage Does and Does Not Prove

### What Code Coverage **Does** Prove
1. **Execution Traceability**: Confirms which instructions, lines, methods, and conditional branches were actually executed at least once during the test suite.
2. **Dead / Untested Path Detection**: Exposes unexercised error paths, unused setters (`Student.setName`/`setEmail`/`setDepartment`), or uncovered standalone entrypoints (`BackendTestingQualityApplication.main`).
3. **Branch Completeness**: Ensures both `true` and `false` outcomes of boundary conditions (`>= 90`, `>= 75`, `>= 60`, `>= 50`, `< 0`, `> 100`) were traversed.

### What Code Coverage **Does Not** Prove
1. **Assertion Quality / Correctness**: A test with zero or weak assertions can execute 100% of lines while failing to verify wrong return values or wrong HTTP status codes.
2. **Missing Requirements & Edge Cases**: Coverage cannot detect requirements that were never implemented (for example, missing optimistic locking or missing pagination on `GET /students`).
3. **Mock Fidelity**: `StudentServiceMockitoTest` hits 100% of `StudentService` branches using a mock `StudentRepository`, which does not prove SQL constraints, transactions, or JPA column lengths work without real integration tests (`StudentControllerMockMvcTest`).
4. **Concurrency, Performance & Security**: High line coverage does not guarantee thread safety under concurrent requests, absence of N+1 queries, or resistance to injection/auth bypasses.

---

## 4. Static Code-Quality Scan & Severity Classification (PMD + SpotBugs)

Tools executed in `mvn clean verify`:
- **PMD 7.3.0** (`reports/pmd-report.xml`): `0` violations across `src/main/java`.
- **PMD CPD 7.3.0**: `0` duplicated token blocks.
- **SpotBugs 4.8.6** (`reports/spotbugs-initial.xml` $\to$ `reports/spotbugs-final.xml`):

| # | Severity | Tool & Rule | Location | Description & Action Taken | Status |
|---|---|---|---|---|---|
| **1** | **HIGH** *(Priority 1)* | SpotBugs `DM_DEFAULT_ENCODING` (I18N) | `BackendTestingQualityApplication.java:66` | `new String(res.getBody().readAllBytes())` relied on platform default charset. **Fix**: Passed explicit `StandardCharsets.UTF_8`. | **Resolved** |
| **2** | **MEDIUM** *(Priority 2)* | SpotBugs `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` (CWE-476) | `BackendTestingQualityApplication.java:54` | Dereferenced `created.getBody().id()` without null guard. **Fix**: Wrapped with `Objects.requireNonNull(...)`. | **Resolved** |
| **3** | **LOW / INFO** *(Priority 2, False Positive)* | SpotBugs `EI_EXPOSE_REP2` (CWE-374) | `StudentController.java:36` | Flags storing injected Spring singleton `StudentService` reference in controller constructor. Expected behavior for Spring constructor DI; documented & accepted. | **Accepted (Spring DI)** |

**Post-Remediation Result (`reports/spotbugs-final.xml`)**: `0` High-severity defects, `0` PMD defects, `1` informational Spring DI finding.
