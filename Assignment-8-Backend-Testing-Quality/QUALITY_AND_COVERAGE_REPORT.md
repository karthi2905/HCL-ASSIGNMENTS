# Assignment 8 — Code Coverage & Code Quality Report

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
| `GradeCalculator` | 146 / 146 (**100.0%**) | 35 / 36 (**97.2%**) | 39 / 39 (**100.0%**) | 6 / 6 (**100.0%**) |
| `GradeCalculator.GradeEvaluation` | 18 / 18 (**100.0%**) | — | 1 / 1 (**100.0%**) | 1 / 1 (**100.0%**) |
| `StudentService` | 139 / 144 (**96.5%**) | 8 / 8 (**100.0%**) | 34 / 34 (**100.0%**) | 7 / 8 (**87.5%**) |
| `StudentController` | 61 / 61 (**100.0%**) | — | 16 / 16 (**100.0%**) | 7 / 7 (**100.0%**) |
| `GlobalExceptionHandler` | 90 / 90 (**100.0%**) | — | 25 / 25 (**100.0%**) | 6 / 6 (**100.0%**) |
| `CreateStudentRequest`, `UpdateMarksRequest`, `StudentResponse` | 58 / 58 (**100.0%**) | — | 10 / 10 (**100.0%**) | 4 / 4 (**100.0%**) |
| `DuplicateEmailException`, `StudentNotFoundException` | 10 / 10 (**100.0%**) | — | 4 / 4 (**100.0%**) | 2 / 2 (**100.0%**) |
| `Student` (JPA entity) | 54 / 66 (**81.8%**) | — | 22 / 28 (**78.6%**) | 11 / 14 (**78.6%**) |
| `BackendTestingQualityApplication` (`main` runner) | 10 / 262 (3.8%) | 0 / 2 (0.0%) | 3 / 53 (5.7%) | 2 / 5 (40.0%) |
| **Domain + Service + Web + Exception + Entity Layers** | **576 / 593 (97.1%)** | **43 / 44 (97.7%)** | **151 / 157 (96.2%)** | **44 / 48 (91.7%)** |

---

## 3. What Code Coverage Does and Does Not Prove

### What Code Coverage **Does** Prove
1. **Execution Traceability**: Confirms which bytecode instructions, lines, methods, and conditional branches were executed at least once during the test suite.
2. **Untested Path Visibility**: Highlights unexercised code paths such as unused entity setters (`Student.setName`/`setEmail`/`setDepartment`), the negative-mark branch inside `calculateClassAverage`, and the standalone `BackendTestingQualityApplication.main` CLI runner.
3. **Boundary Branch Exercise**: Verifies that every grading cutoff branch (`>= 90`, `>= 75`, `>= 60`, `>= 50`, `< 0`, `> 100`) executed both `true` and `false` transitions.

### What Code Coverage **Does Not** Prove
1. **Assertion Strength & Business Correctness**: Executing 100% of lines proves only that code ran without crashing; it does not prove strong assertions (e.g., forgetting to check HTTP headers or returned grades would still produce 100% line coverage).
2. **Missing Requirements**: Coverage only measures implemented code; it cannot expose omitted features (e.g., pagination, optimistic locking `@Version`, or authentication).
3. **Mocked Dependency Accuracy**: `StudentServiceMockitoTest` covers `StudentService` against a mock `StudentRepository`, which does not prove SQL uniqueness constraints or JPA mappings work without integration tests (`StudentControllerMockMvcTest`).
4. **Concurrency, Performance & Security**: High line/branch coverage offers no guarantee against race conditions, N+1 queries, memory leaks, or security misconfigurations.

---

## 4. Static Code-Quality Scan & Severity Classification (PMD + SpotBugs)

Tools executed during `mvn clean verify`:
- **PMD 7.3.0** (`reports/pmd-report.xml`): `0` violations across `src/main/java`.
- **PMD CPD 7.3.0** (`reports/cpd-report.xml`): `0` duplicated token blocks.
- **SpotBugs 4.8.6** (`reports/spotbugs-initial.xml` $\to$ `reports/spotbugs-final.xml`):

| # | Severity | Tool & Rule | Location | Description & Remediation | Status |
|---|---|---|---|---|---|
| **1** | **MEDIUM** *(Priority 2)* | SpotBugs `EI_EXPOSE_REP2` (`MALICIOUS_CODE`, CWE-374) | `StudentController.java:36` | Flags storing the Spring constructor-injected `StudentService` reference in a controller field. Standard immutable Spring bean DI pattern; documented and accepted. | **Accepted (Spring DI)** |
| **2** | **LOW** *(Priority 3)* | SpotBugs `REC_CATCH_EXCEPTION` (`STYLE`) | `BackendTestingQualityApplication.java:34` | `pretty(String)` caught overly broad `Exception` when only `JsonProcessingException` is thrown by Jackson `ObjectMapper`. **Fix**: Narrowed catch clause to `JsonProcessingException`. | **Resolved** |

**Post-Remediation Result (`reports/spotbugs-final.xml`)**: `0` High-severity defects, `0` PMD/CPD defects, `0` style defects (`1` accepted Spring DI informational finding).
