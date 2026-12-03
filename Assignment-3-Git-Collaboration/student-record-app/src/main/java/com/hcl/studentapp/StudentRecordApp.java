package com.hcl.studentapp;

import java.util.List;
import java.util.Optional;

/**
 * Student Record Application (final post-merge state).
 */
public class StudentRecordApp {

    private static final String APP_BANNER = "=== Student Record Application (v1.1 - Release & Honors Edition) ===";
    private static final int HONORS_THRESHOLD = 80;

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(101, "Aarav Sharma", "CSE", 92),
                new Student(102, "Bhavya Nair", "ECE", 78),
                new Student(103, "Chirag Patel", "IT", 85),
                new Student(104, "Divya Iyer", "CSE", 90),
                new Student(105, "Eshan Verma", "MECH", 64)
        );

        System.out.println(APP_BANNER);
        System.out.println("Total Enrolled Students: " + students.size());
        students.forEach(s -> System.out.printf("  ID: %d | %-14s | %-4s | Marks: %d%n",
                s.id(), s.name(), s.department(), s.marks()));

        System.out.println("\n--- Honors Roster (Marks >= " + HONORS_THRESHOLD + ") ---");
        students.stream()
                .filter(s -> s.marks() >= HONORS_THRESHOLD)
                .forEach(s -> System.out.printf("  * %s (%s) - %d%n", s.name(), s.department(), s.marks()));

        System.out.println("\n--- Student Lookup (ID 103) ---");
        Optional<Student> match = findById(students, 103);
        System.out.println(match.map(Student::toString).orElse("Student not found"));
    }

    public static Optional<Student> findById(List<Student> students, int id) {
        return students.stream()
                .filter(student -> student.id() == id)
                .findFirst();
    }
}
