package com.foodordering.identity.api;

import com.foodordering.identity.api.dto.ForgotPasswordRequest;
import com.foodordering.identity.api.dto.ForgotPasswordResponse;
import com.foodordering.identity.api.dto.LoginRequest;
import com.foodordering.identity.api.dto.LoginResponse;
import com.foodordering.identity.api.dto.LogoutRequest;
import com.foodordering.identity.api.dto.RefreshTokenRequest;
import com.foodordering.identity.api.dto.RefreshTokenResponse;
import com.foodordering.identity.api.dto.RegisterRequest;
import com.foodordering.identity.api.dto.ResetPasswordRequest;
import com.foodordering.identity.api.dto.UserProfileResponse;
import com.foodordering.identity.api.mapper.IdentityApiMapper;
import com.foodordering.identity.application.AuthService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.constants.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUTH)
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;
    private final IdentityApiMapper mapper;

    public AuthController(AuthService authService, IdentityApiMapper mapper) {
        this.authService = authService;
        this.mapper = mapper;
    }

    @PostMapping(ApiPaths.REGISTER)
    @Operation(summary = "Register a customer user")
    public ResponseEntity<ApiResponse<UserProfileResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserProfileResponse response = mapper.toResponse(authService.registerCustomer(
                request.email(),
                request.password(),
                request.fullName()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));
    }

    @PostMapping(ApiPaths.LOGIN)
    @Operation(summary = "Authenticate and receive a JWT access token")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(
                "Login successful",
                mapper.toResponse(authService.login(request.email(), request.password()))
        );
    }

    @PostMapping(ApiPaths.REFRESH)
    @Operation(summary = "Exchange a refresh token for a new JWT access token")
    public ApiResponse<RefreshTokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(
                "Token refreshed",
                mapper.toResponse(authService.refresh(request.refreshToken()))
        );
    }

    @PostMapping(ApiPaths.LOGOUT)
    @Operation(summary = "Revoke a refresh token")
    public ApiResponse<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request.refreshToken());
        return ApiResponse.success("Logout successful", null);
    }

    @PostMapping(ApiPaths.FORGOT_PASSWORD)
    @Operation(summary = "Create a local development password reset token")
    public ApiResponse<ForgotPasswordResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ApiResponse.success(
                "Password reset token created",
                mapper.toResponse(authService.requestPasswordReset(request.email()))
        );
    }

    @PostMapping(ApiPaths.RESET_PASSWORD)
    @Operation(summary = "Reset a password with a password reset token")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.resetToken(), request.newPassword());
        return ApiResponse.success("Password reset successful", null);
    }
}
