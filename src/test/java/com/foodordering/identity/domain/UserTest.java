package com.foodordering.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void registerCustomerNormalizesEmailAndDefaultsRole() {
        User user = User.registerCustomer(" CUSTOMER@Example.COM ", "$2a$hash", "Customer One");

        assertThat(user.email()).isEqualTo("customer@example.com");
        assertThat(user.role()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void updateProfileKeepsIdentityAndRole() {
        User user = new User(1L, "customer@example.com", "$2a$hash", "Customer One", Role.CUSTOMER, java.time.Instant.now());

        User updated = user.updateProfile("Updated Customer");

        assertThat(updated.id()).isEqualTo(user.id());
        assertThat(updated.email()).isEqualTo(user.email());
        assertThat(updated.role()).isEqualTo(user.role());
        assertThat(updated.fullName()).isEqualTo("Updated Customer");
    }

    @Test
    void changePasswordReplacesOnlyPasswordHash() {
        User user = new User(1L, "customer@example.com", "$2a$old", "Customer One", Role.CUSTOMER, java.time.Instant.now());

        User updated = user.changePassword("$2a$new");

        assertThat(updated.passwordHash()).isEqualTo("$2a$new");
        assertThat(updated.email()).isEqualTo(user.email());
        assertThat(updated.fullName()).isEqualTo(user.fullName());
        assertThat(updated.role()).isEqualTo(user.role());
    }
}
