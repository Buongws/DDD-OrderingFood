package com.foodordering.identity.api.mapper;

import com.foodordering.identity.application.AuthResult;
import com.foodordering.identity.application.UserProfile;
import com.foodordering.identity.api.dto.LoginResponse;
import com.foodordering.identity.api.dto.UserProfileResponse;
import org.springframework.stereotype.Component;

@Component
public class IdentityApiMapper {

    public UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(profile.id(), profile.email(), profile.fullName(), profile.role());
    }

    public LoginResponse toResponse(AuthResult result) {
        return new LoginResponse(
                result.accessToken(),
                result.tokenType(),
                result.expiresInSeconds(),
                toResponse(result.profile())
        );
    }
}
