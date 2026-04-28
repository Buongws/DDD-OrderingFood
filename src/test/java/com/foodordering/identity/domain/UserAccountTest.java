package com.foodordering.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserAccountTest {

    @Test
    void registerCustomerNormalizesEmailAndDefaultsRole() {
        UserAccount user = UserAccount.registerCustomer(" CUSTOMER@Example.COM ", "$2a$hash", "Customer One");

        assertThat(user.email()).isEqualTo("customer@example.com");
        assertThat(user.role()).isEqualTo(UserRole.CUSTOMER);
    }
}
