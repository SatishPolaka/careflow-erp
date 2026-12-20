package com.careflow.auth.dto.response;

public record LoginResponse(
    String accessToken, String tokenType, long expiresInSeconds, UserResponse user
) {}