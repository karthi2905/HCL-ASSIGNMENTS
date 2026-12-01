package com.hcl.assignment1;

/**
 * Immutable data carrier representing a student and their assessment marks.
 *
 * @param id    unique positive student identifier
 * @param name  non-blank student full name
 * @param marks assessment score in the range 0 to 100
 */
public record Student(int id, String name, int marks) {

    public Student {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100: " + marks);
        }
    }
}
