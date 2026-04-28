package com.foodordering.identity.api.dto;

import com.foodordering.identity.domain.UserRole;

public record UserProfileResponse(
        Long id,
        String email,
        String fullName,
        UserRole role
) {
}
