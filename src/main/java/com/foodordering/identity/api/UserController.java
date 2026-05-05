package com.foodordering.identity.api;

import com.foodordering.identity.api.dto.UpdateProfileRequest;
import com.foodordering.identity.api.dto.UserProfileResponse;
import com.foodordering.identity.api.mapper.IdentityApiMapper;
import com.foodordering.identity.application.AuthService;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.constants.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.USERS)
@Tag(name = "Users")
public class UserController {

    private final AuthService authService;
    private final IdentityApiMapper mapper;

    public UserController(AuthService authService, IdentityApiMapper mapper) {
        this.authService = authService;
        this.mapper = mapper;
    }

    @GetMapping(ApiPaths.ME)
    @Operation(summary = "Return the current authenticated user's profile")
    public ApiResponse<UserProfileResponse> me(Principal principal) {
        return ApiResponse.success(
                "Current user profile",
                mapper.toResponse(authService.getCurrentProfile(principal.getName()))
        );
    }

    @PatchMapping(ApiPaths.ME)
    @Operation(summary = "Update the current authenticated user's profile")
    public ApiResponse<UserProfileResponse> updateMe(
            Principal principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ApiResponse.success(
                "Profile updated",
                mapper.toResponse(authService.updateCurrentProfile(principal.getName(), request.fullName()))
        );
    }
}
