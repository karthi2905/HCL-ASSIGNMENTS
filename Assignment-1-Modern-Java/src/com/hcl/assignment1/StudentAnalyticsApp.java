package com.hcl.assignment1;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Assignment 1 - Modern Java (8-21)
 * Demonstrates records, functional interfaces (Predicate, Function, Consumer),
 * Stream pipelines, Optional, switch expressions, and text blocks.
 */
public class StudentAnalyticsApp {

    private static final int PASS_MARK = 50;

    public static void main(String[] args) {
        // 1. Store at least ten students in an immutable List collection
        List<Student> students = List.of(
                new Student(101, "Aarav Sharma", 92),
                new Student(102, "Bhavya Nair", 78),
                new Student(103, "Chirag Patel", 45),
                new Student(104, "Divya Iyer", 86),
                new Student(105, "Eshan Verma", 50),
                new Student(106, "Farah Khan", 64),
                new Student(107, "Gautam Rao", 38),
                new Student(108, "Harini Menon", 95),
                new Student(109, "Ishaan Gupta", 55),
                new Student(110, "Jhanvi Reddy", 71),
                new Student(111, "Kiran Das", 49),
                new Student(112, "Lavanya Joshi", 83)
        );

        // 2. Predicate, Function, and Consumer
        Predicate<Student> hasPassed = student -> student.marks() >= PASS_MARK;

        Function<Student, String> toDisplayString = student ->
                "ID: %-3d | Name: %-15s | Marks: %3d | Grade: %s"
                        .formatted(student.id(), student.name(), student.marks(), mapMarksToGrade(student.marks()));

        Consumer<String> printResult = System.out::println;

        System.out.println("=== Passed Students (Marks >= 50) ===");
        students.stream()
                .filter(hasPassed)
                .map(toDisplayString)
                .forEach(printResult);

        // 3. Stream pipelines for passed count, highest mark, and average mark
        long passedCount = students.stream()
                .filter(hasPassed)
                .count();

        int highestMark = students.stream()
                .mapToInt(Student::marks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);

        String topScorer = students.stream()
                .max(Comparator.comparingInt(Student::marks))
                .map(s -> "%s (%d)".formatted(s.name(), s.marks()))
                .orElse("N/A");

        // 4. Optional-based safe student search
        System.out.println("\n=== Safe Student Search (Optional) ===");
        int existingId = 104;
        int missingId = 999;

        findStudentById(students, existingId)
                .map(toDisplayString)
                .ifPresentOrElse(
                        found -> System.out.println("Search ID " + existingId + " -> Found: " + found),
                        () -> System.out.println("Search ID " + existingId + " -> No student found.")
                );

        String missingSearchMessage = findStudentById(students, missingId)
                .map(toDisplayString)
                .orElse("No student found with ID " + missingId);
        System.out.println("Search ID " + missingId + " -> " + missingSearchMessage);

        // 5. Text-block based report using switch-expression grade mapping
        String report = buildReport(students, passedCount, highestMark, averageMark, topScorer);
        System.out.println("\n" + report);
    }

    /**
     * Searches for a student by ID and wraps the result in an Optional.
     */
    public static Optional<Student> findStudentById(List<Student> students, int id) {
        return students.stream()
                .filter(student -> student.id() == id)
                .findFirst();
    }

    /**
     * Maps numerical marks (0-100) to letter grades using a switch expression.
     */
    public static String mapMarksToGrade(int marks) {
        return switch (marks / 10) {
            case 10, 9 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }

    /**
     * Generates a formatted summary report using a Java Text Block.
     */
    public static String buildReport(
            List<Student> students,
            long passedCount,
            int highestMark,
            double averageMark,
            String topScorer
    ) {
        long totalStudents = students.size();
        long failedCount = totalStudents - passedCount;
        double passPercentage = (passedCount * 100.0) / totalStudents;

        String studentRows = students.stream()
                .map(s -> "  %-5d %-16s %5d     %-4s   %s".formatted(
                        s.id(),
                        s.name(),
                        s.marks(),
                        mapMarksToGrade(s.marks()),
                        s.marks() >= PASS_MARK ? "PASS" : "FAIL"
                ))
                .collect(Collectors.joining("\n"));

        return """
                ============================================================
                                STUDENT PERFORMANCE REPORT
                ============================================================
                Total Students   : %d
                Passed (>= %d)   : %d
                Failed (<  %d)   : %d
                Pass Percentage  : %.2f%%
                Highest Mark     : %d  (Top Scorer: %s)
                Average Mark     : %.2f
                ------------------------------------------------------------
                ID    Name             Marks    Grade   Status
                ------------------------------------------------------------
                %s
                ============================================================
                """.formatted(
                totalStudents,
                PASS_MARK,
                passedCount,
                PASS_MARK,
                failedCount,
                passPercentage,
                highestMark,
                topScorer,
                averageMark,
                studentRows
        );
    }
}
