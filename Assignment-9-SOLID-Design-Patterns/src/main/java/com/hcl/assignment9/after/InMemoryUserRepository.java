package com.hcl.assignment9.after;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Single Responsibility: persists User records in memory.
 * Can be replaced with JdbcUserRepository or JpaUserRepository without changing services.
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> store = new LinkedHashMap<>();

    @Override
    public boolean existsByEmail(String normalizedEmail) {
        return store.containsKey(normalizedEmail);
    }

    @Override
    public User save(User user) {
        store.put(user.email(), user);
        System.out.println("[AFTER][DB] Saved user: " + user.name() + " <" + user.email() + ">");
        return user;
    }

    @Override
    public Optional<User> findByEmail(String normalizedEmail) {
        return Optional.ofNullable(store.get(normalizedEmail));
    }

    @Override
    public int count() {
        return store.size();
    }
}
