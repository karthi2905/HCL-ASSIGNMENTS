package com.hcl.assignment9.after;

import java.util.Optional;

/**
 * Abstraction for user persistence (Repository pattern + DIP).
 */
public interface UserRepository {
    boolean existsByEmail(String normalizedEmail);
    User save(User user);
    Optional<User> findByEmail(String normalizedEmail);
    int count();
}
