package com.foodordering.identity.api;

import com.foodordering.identity.domain.UserRole;

public record UserProfileResponse(
        Long id,
        String email,
        String fullName,
        UserRole role
) {
}
