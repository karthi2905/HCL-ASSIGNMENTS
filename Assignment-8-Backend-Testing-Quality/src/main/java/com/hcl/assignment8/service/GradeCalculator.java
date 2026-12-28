package com.hcl.assignment8.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Pure domain calculator evaluating letter grades, GPA points, pass/distinction flags,
 * and class averages across valid boundary marks (0..100).
 */
@Component
public class GradeCalculator {

    public record GradeEvaluation(int marks, String letterGrade, double gpaPoints, boolean passed, boolean distinction) {
    }

    public GradeEvaluation evaluate(int marks) {
        validateMarksRange(marks);
        return new GradeEvaluation(
                marks,
                computeLetterGrade(marks),
                computeGpaPoints(marks),
                marks >= 50,
                marks >= 75
        );
    }

    public String computeLetterGrade(int marks) {
        validateMarksRange(marks);
        if (marks >= 90) {
            return "A+";
        }
        if (marks >= 75) {
            return "A";
        }
        if (marks >= 60) {
            return "B";
        }
        if (marks >= 50) {
            return "C";
        }
        return "F";
    }

    public double computeGpaPoints(int marks) {
        validateMarksRange(marks);
        if (marks >= 90) {
            return 10.0;
        }
        if (marks >= 75) {
            return 9.0;
        }
        if (marks >= 60) {
            return 7.5;
        }
        if (marks >= 50) {
            return 6.0;
        }
        return 0.0;
    }

    public double calculateClassAverage(List<Integer> marksList) {
        if (marksList == null || marksList.isEmpty()) {
            throw new IllegalArgumentException("Marks list must not be null or empty");
        }
        double sum = 0.0;
        for (Integer m : marksList) {
            if (m == null || m < 0 || m > 100) {
                throw new IllegalArgumentException("Invalid mark in list: " + m);
            }
            sum += m;
        }
        return BigDecimal.valueOf(sum / marksList.size())
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private void validateMarksRange(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got: " + marks);
        }
    }
}
