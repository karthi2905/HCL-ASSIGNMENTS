package com.hcl.assignment1;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Assignment 1 - Student Filtering with Functional Interfaces
 * Demonstrates a Student record stored in a collection alongside
 * Predicate, Function, and Consumer.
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

        // 2. Use Predicate to filter, Function to format, and Consumer to print
        Predicate<Student> hasPassed = student -> student.marks() >= PASS_MARK;

        Function<Student, String> toDisplayString = student ->
                "ID: %-3d | Name: %-15s | Marks: %3d"
                        .formatted(student.id(), student.name(), student.marks());

        Consumer<String> printResult = System.out::println;

        System.out.println("=== Total Students Stored: " + students.size() + " ===");
        System.out.println("=== Passed Students (Marks >= " + PASS_MARK + ") ===");
        students.stream()
                .filter(hasPassed)
                .map(toDisplayString)
                .forEach(printResult);
    }
}
