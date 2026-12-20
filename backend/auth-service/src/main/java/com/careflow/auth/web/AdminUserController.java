package com.careflow.auth.web;

import com.careflow.auth.common.ApiResponse;
import com.careflow.auth.common.PageResponse;
import com.careflow.auth.dto.request.*;
import com.careflow.auth.dto.response.UserResponse;
import com.careflow.auth.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final AdminUserService service;
    public AdminUserController(AdminUserService service) { this.service = service; }

    @GetMapping
    public ApiResponse<PageResponse<UserResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "username,asc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Users retrieved successfully", service.list(search, status, role, p));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("User retrieved successfully", service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User created successfully", service.create(req)));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<UserResponse> changeStatus(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateUserStatusRequest req,
                                                  Authentication auth) {
        return ApiResponse.ok("User status updated successfully",
                service.changeStatus(id, req, auth.getName()));
    }

    @PatchMapping("/{id}/roles")
    public ApiResponse<UserResponse> replaceRoles(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateUserRolesRequest req) {
        return ApiResponse.ok("User roles updated successfully", service.replaceRoles(id, req));
    }

    @PatchMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordRequest req) {
        service.resetPassword(id, req);
        return ApiResponse.ok("Password reset successfully", null);
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }
}