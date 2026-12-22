package com.hcl.assignment7;

import com.hcl.assignment7.service.GradeCalculator;
import com.hcl.assignment7.service.GradeCalculator.GradeEvaluation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit and parameterized boundary tests for GradeCalculator.
 */
class GradeCalculatorTest {

    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator();
    }

    @ParameterizedTest(name = "Boundary mark {0} -> grade={1}, gpa={2}, passed={3}, distinction={4}")
    @CsvSource({
            "0,   F,  0.0,  false, false",
            "49,  F,  0.0,  false, false",
            "50,  C,  6.0,  true,  false",
            "59,  C,  6.0,  true,  false",
            "60,  B,  7.5,  true,  false",
            "74,  B,  7.5,  true,  false",
            "75,  A,  9.0,  true,  true",
            "89,  A,  9.0,  true,  true",
            "90,  A+, 10.0, true,  true",
            "100, A+, 10.0, true,  true"
    })
    @DisplayName("Parameterized boundary marks evaluation (0, 49, 50, 74, 75, 100)")
    void boundaryMarksEvaluation(
            int marks,
            String expectedGrade,
            double expectedGpa,
            boolean expectedPass,
            boolean expectedDistinction
    ) {
        GradeEvaluation result = calculator.evaluate(marks);
        assertAll(
                () -> assertEquals(marks, result.marks()),
                () -> assertEquals(expectedGrade, result.letterGrade()),
                () -> assertEquals(expectedGpa, result.gpaPoints()),
                () -> assertEquals(expectedPass, result.passed()),
                () -> assertEquals(expectedDistinction, result.distinction())
        );
    }

    @ParameterizedTest(name = "Out-of-range mark {0} throws IllegalArgumentException")
    @ValueSource(ints = {-100, -1, 101, 250})
    @DisplayName("Rejects out-of-range marks below 0 or above 100")
    void rejectsInvalidMarks(int invalidMarks) {
        assertThrows(IllegalArgumentException.class, () -> calculator.evaluate(invalidMarks));
        assertThrows(IllegalArgumentException.class, () -> calculator.computeLetterGrade(invalidMarks));
        assertThrows(IllegalArgumentException.class, () -> calculator.computeGpaPoints(invalidMarks));
    }

    @Test
    @DisplayName("Computes rounded class average and rejects invalid or empty mark lists")
    void classAverageComputationAndValidation() {
        assertEquals(74.33, calculator.calculateClassAverage(List.of(50, 74, 99)));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateClassAverage(null));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateClassAverage(List.of()));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateClassAverage(Arrays.asList(80, null)));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateClassAverage(List.of(80, 105)));
    }
}
