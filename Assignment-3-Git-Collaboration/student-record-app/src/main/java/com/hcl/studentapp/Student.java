package com.hcl.studentapp;

/**
 * Immutable student record storing ID, full name, department, and marks.
 */
public record Student(int id, String name, String department, int marks) {

    public Student {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department must not be blank");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100: " + marks);
        }
    }
}
