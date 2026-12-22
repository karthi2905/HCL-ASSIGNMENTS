# Assignment 7 — Backend Testing and Code Quality

A Spring Boot 3.3.5 project demonstrating multi-layer backend testing (**JUnit 5** unit & parameterized boundary tests, **Mockito** repository mocking, **MockMvc** integration tests), **JaCoCo** code coverage reporting, and **PMD + SpotBugs** static code-quality analysis.

## Requirements Covered

1. **JUnit 5 Unit Tests**: [`GradeCalculatorTest.java`](src/test/java/com/hcl/assignment7/GradeCalculatorTest.java) verifies grade calculation, GPA mapping, pass/distinction flags, and class averages.
2. **Parameterized Boundary Tests**: `@ParameterizedTest` + `@CsvSource` tests exact boundary marks **`0, 49, 50, 74, 75, 100`** (plus `59, 60, 89, 90`) and `@ValueSource` rejects invalid marks `< 0` and `> 100`.
3. **Mockito Repository Mocking**: [`StudentServiceMockitoTest.java`](src/test/java/com/hcl/assignment7/StudentServiceMockitoTest.java) mocks `StudentRepository` (`@Mock`, `@Spy GradeCalculator`, `@InjectMocks StudentService`), verifying email normalization, `ArgumentCaptor` grade persistence, `never().save(...)` on duplicate email, and `StudentNotFoundException` handling.
4. **MockMvc Integration Tests**: [`StudentControllerMockMvcTest.java`](src/test/java/com/hcl/assignment7/StudentControllerMockMvcTest.java) runs `@SpringBootTest` + `@AutoConfigureMockMvc` against H2 (`POST` `201 + Location`, `GET`, `PATCH` boundary `74 -> 75`, `DELETE` `204`, `400`/`404`/`409` `ProblemDetail`).
5. **JaCoCo Code Coverage Report**: Generated via `jacoco-maven-plugin:0.8.12` and archived in [`reports/jacoco-coverage.csv`](reports/jacoco-coverage.csv) & [`reports/jacoco-coverage.xml`](reports/jacoco-coverage.xml), with analysis of what coverage proves and does not prove in [`QUALITY_AND_COVERAGE_REPORT.md`](QUALITY_AND_COVERAGE_REPORT.md).
6. **Code-Quality Scan & Severity Classification**: Executed **PMD 7.3.0** + **CPD** + **SpotBugs 4.8.6**; classified and resolved High/Medium findings (`spotbugs-initial.xml` $\to$ `spotbugs-final.xml`) in [`QUALITY_AND_COVERAGE_REPORT.md`](QUALITY_AND_COVERAGE_REPORT.md).

## Files

- [pom.xml](pom.xml) — Spring Boot 3.3.5, Web, Data JPA, Validation, H2, JaCoCo `0.8.12`, PMD `3.25.0`, SpotBugs `4.8.6.4`
- [GradeCalculator.java](src/main/java/com/hcl/assignment7/service/GradeCalculator.java) — grade, GPA, distinction, and class average logic
- [StudentService.java](src/main/java/com/hcl/assignment7/service/StudentService.java) & [StudentController.java](src/main/java/com/hcl/assignment7/controller/StudentController.java) — service & REST API
- [GlobalExceptionHandler.java](src/main/java/com/hcl/assignment7/exception/GlobalExceptionHandler.java) — RFC 9457 `ProblemDetail` handler
- [GradeCalculatorTest.java](src/test/java/com/hcl/assignment7/GradeCalculatorTest.java), [StudentServiceMockitoTest.java](src/test/java/com/hcl/assignment7/StudentServiceMockitoTest.java), [StudentControllerMockMvcTest.java](src/test/java/com/hcl/assignment7/StudentControllerMockMvcTest.java) — 23 JUnit 5 tests
- [QUALITY_AND_COVERAGE_REPORT.md](QUALITY_AND_COVERAGE_REPORT.md) — coverage breakdown, coverage limitations, and static scan severity log
- [reports/](reports/) — archived Surefire test reports, JaCoCo CSV/XML, PMD XML, initial & final SpotBugs XML
- [sample-output.txt](sample-output.txt) & [sample-output.png](sample-output.png) — verification & live API output

## How to Run & Verify

```bash
cd Assignment-7-Backend-Testing-Quality
mvn clean verify
java -jar target/backend-testing-quality-1.0.0.jar
```
