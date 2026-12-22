package com.hcl.assignment7.exception;

/**
 * Thrown when registering a student with an email that already exists.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Student with email already exists: " + email);
    }
}
