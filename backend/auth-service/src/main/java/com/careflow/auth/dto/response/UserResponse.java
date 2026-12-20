package com.careflow.auth.dto.response;

import java.time.OffsetDateTime;
import java.util.List;

public record UserResponse(
    Long id, String username, String fullName, String email,
    String status, Boolean mustChangePassword,
    List<String> roles, OffsetDateTime createdAt, OffsetDateTime updatedAt
) {}