package com.hcl.assignment8.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("Student with email '" + email + "' already exists");
    }
}
