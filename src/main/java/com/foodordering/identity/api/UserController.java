package com.foodordering.identity.api;

import com.foodordering.identity.api.dto.UserProfileResponse;
import com.foodordering.identity.api.mapper.IdentityApiMapper;
import com.foodordering.identity.application.GetCurrentUserUseCase;
import com.foodordering.shared.api.ApiResponse;
import com.foodordering.shared.constants.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.USERS)
@Tag(name = "Users")
public class UserController {

    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final IdentityApiMapper mapper;

    public UserController(GetCurrentUserUseCase getCurrentUserUseCase, IdentityApiMapper mapper) {
        this.getCurrentUserUseCase = getCurrentUserUseCase;
        this.mapper = mapper;
    }

    @GetMapping(ApiPaths.ME)
    @Operation(summary = "Return the current authenticated user's profile")
    public ApiResponse<UserProfileResponse> me(Principal principal) {
        return ApiResponse.success(
                "Current user profile",
                mapper.toResponse(getCurrentUserUseCase.getCurrentProfile(principal.getName()))
        );
    }
}
