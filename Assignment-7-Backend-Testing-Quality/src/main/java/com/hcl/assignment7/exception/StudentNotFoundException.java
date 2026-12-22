package com.hcl.assignment7.exception;

/**
 * Thrown when a Student ID does not exist in the repository.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("Student not found with ID: " + id);
    }
}
