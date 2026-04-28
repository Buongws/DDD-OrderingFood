package com.foodordering.identity.application;

import com.foodordering.identity.domain.UserRole;

public record UserProfile(
        Long id,
        String email,
        String fullName,
        UserRole role
) {
}
