package com.hcl.assignment9.after;

/**
 * Immutable domain model representing a registered student/user.
 */
public record User(String name, String email, String passwordHash) {
}
