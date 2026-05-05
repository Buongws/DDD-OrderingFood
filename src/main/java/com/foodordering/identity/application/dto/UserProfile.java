package com.foodordering.identity.application.dto;

import com.foodordering.identity.domain.Role;

public record UserProfile(
        Long id,
        String email,
        String fullName,
        Role role
) {
}
