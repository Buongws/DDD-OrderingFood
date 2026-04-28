package com.foodordering.identity.domain;

import java.time.Instant;
import java.util.Objects;

public class UserAccount {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String fullName;
    private final UserRole role;
    private final Instant createdAt;

    public UserAccount(Long id, String email, String passwordHash, String fullName, UserRole role, Instant createdAt) {
        this.id = id;
        this.email = normalizeEmail(email);
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
        this.fullName = Objects.requireNonNull(fullName, "fullName must not be null").trim();
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static UserAccount registerCustomer(String email, String passwordHash, String fullName) {
        return new UserAccount(null, email, passwordHash, fullName, UserRole.CUSTOMER, Instant.now());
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

    public UserRole role() {
        return role;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
