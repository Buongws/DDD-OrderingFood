package com.foodordering.identity.api.dto;

import com.foodordering.identity.domain.Role;

public record UserProfileResponse(
        Long id,
        String email,
        String fullName,
        Role role
) {
}
