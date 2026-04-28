package com.foodordering.identity.api;

import com.foodordering.identity.application.AuthResult;
import com.foodordering.identity.application.UserProfile;
import org.springframework.stereotype.Component;

@Component
public class IdentityApiMapper {

    UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(profile.id(), profile.email(), profile.fullName(), profile.role());
    }

    LoginResponse toResponse(AuthResult result) {
        return new LoginResponse(
                result.accessToken(),
                result.tokenType(),
                result.expiresInSeconds(),
                toResponse(result.profile())
        );
    }
}
