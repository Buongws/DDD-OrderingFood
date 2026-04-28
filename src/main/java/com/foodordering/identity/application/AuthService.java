package com.foodordering.identity.application;

import com.foodordering.identity.application.dto.AuthResult;
import com.foodordering.identity.application.dto.ForgotPasswordResult;
import com.foodordering.identity.application.dto.TokenRefreshResult;
import com.foodordering.identity.application.dto.UserProfile;

public interface AuthService {

    UserProfile registerCustomer(String email, String rawPassword, String fullName);

    AuthResult login(String email, String rawPassword);

    TokenRefreshResult refresh(String refreshToken);

    void logout(String refreshToken);

    ForgotPasswordResult requestPasswordReset(String email);

    void resetPassword(String resetToken, String newPassword);

    UserProfile getCurrentProfile(String email);

    UserProfile updateCurrentProfile(String email, String fullName);
}
