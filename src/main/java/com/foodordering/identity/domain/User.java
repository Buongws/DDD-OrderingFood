package com.foodordering.identity.domain;

import java.time.Instant;
import java.util.Objects;

public class User {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String fullName;
    private final Role role;
    private final Instant createdAt;

    public User(Long id, String email, String passwordHash, String fullName, Role role, Instant createdAt) {
        this.id = id;
        this.email = normalizeEmail(email);
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
        this.fullName = Objects.requireNonNull(fullName, "fullName must not be null").trim();
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static User registerCustomer(String email, String passwordHash, String fullName) {
        return new User(null, email, passwordHash, fullName, Role.CUSTOMER, Instant.now());
    }

    public User updateProfile(String fullName) {
        return new User(id, email, passwordHash, fullName, role, createdAt);
    }

    public User changePassword(String passwordHash) {
        return new User(id, email, passwordHash, fullName, role, createdAt);
    }

    private static String normalizeEmail(String email) {
        return Objects.requireNonNull(email, "email must not be null").trim().toLowerCase();
    }

    public Long id() {
        return id;
    }

    public String email() {
        return email;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public String fullName() {
        return fullName;
    }

    public Role role() {
        return role;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
