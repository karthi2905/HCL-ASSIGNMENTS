package com.hcl.assignment7.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Pure domain calculator evaluating letter grades, GPA points, pass/distinction status,
 * and weighted averages with strict boundary validation (0..100).
 */
@Component
public class GradeCalculator {

    public record GradeEvaluation(int marks, String letterGrade, double gpaPoints, boolean passed, boolean distinction) {
    }

    public GradeEvaluation evaluate(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got: " + marks);
        }
        String grade = computeLetterGrade(marks);
        double gpa = computeGpaPoints(marks);
        boolean passed = marks >= 50;
        boolean distinction = marks >= 75;
        return new GradeEvaluation(marks, grade, gpa, passed, distinction);
    }

    public String computeLetterGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got: " + marks);
        }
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
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got: " + marks);
        }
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
}
