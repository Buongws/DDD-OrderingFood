package com.foodordering.identity.api.mapper;

import com.foodordering.identity.api.dto.ForgotPasswordResponse;
import com.foodordering.identity.api.dto.LoginResponse;
import com.foodordering.identity.api.dto.RefreshTokenResponse;
import com.foodordering.identity.api.dto.UserProfileResponse;
import com.foodordering.identity.application.dto.AuthResult;
import com.foodordering.identity.application.dto.ForgotPasswordResult;
import com.foodordering.identity.application.dto.TokenRefreshResult;
import com.foodordering.identity.application.dto.UserProfile;
import org.springframework.stereotype.Component;

@Component
public class IdentityApiMapper {

    public UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(profile.id(), profile.email(), profile.fullName(), profile.role());
    }

    public LoginResponse toResponse(AuthResult result) {
        return new LoginResponse(
                result.accessToken(),
                result.refreshToken(),
                result.tokenType(),
                result.expiresInSeconds(),
                toResponse(result.profile())
        );
    }

    public RefreshTokenResponse toResponse(TokenRefreshResult result) {
        return new RefreshTokenResponse(
                result.accessToken(),
                result.tokenType(),
                result.expiresInSeconds()
        );
    }

    public ForgotPasswordResponse toResponse(ForgotPasswordResult result) {
        return new ForgotPasswordResponse(result.resetToken(), result.expiresInSeconds());
    }
}
