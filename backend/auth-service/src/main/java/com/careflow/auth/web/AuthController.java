package com.careflow.auth.web;

import com.careflow.auth.common.ApiResponse;
import com.careflow.auth.dto.request.ChangePasswordRequest;
import com.careflow.auth.dto.request.LoginRequest;
import com.careflow.auth.dto.response.LoginResponse;
import com.careflow.auth.dto.response.UserResponse;
import com.careflow.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Login successful", service.login(req));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(Authentication auth) {
        return ApiResponse.ok("User retrieved successfully", service.me(auth.getName()));
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(Authentication auth, @Valid @RequestBody ChangePasswordRequest req) {
        service.changePassword(auth.getName(), req);
        return ApiResponse.ok("Password changed successfully", null);
    }
}