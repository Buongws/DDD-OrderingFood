package com.foodordering.identity.api;

import com.foodordering.identity.application.AuthApplicationService;
import com.foodordering.identity.api.dto.LoginRequest;
import com.foodordering.identity.api.dto.LoginResponse;
import com.foodordering.identity.api.dto.RegisterRequest;
import com.foodordering.identity.api.dto.UserProfileResponse;
import com.foodordering.identity.api.mapper.IdentityApiMapper;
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

    private final AuthApplicationService authApplicationService;
    private final IdentityApiMapper mapper;

    public AuthController(AuthApplicationService authApplicationService, IdentityApiMapper mapper) {
        this.authApplicationService = authApplicationService;
        this.mapper = mapper;
    }

    @PostMapping(ApiPaths.REGISTER)
    @Operation(summary = "Register a customer user")
    public ResponseEntity<ApiResponse<UserProfileResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserProfileResponse response = mapper.toResponse(authApplicationService.registerCustomer(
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
                mapper.toResponse(authApplicationService.login(request.email(), request.password()))
        );
    }
}
