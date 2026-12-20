package com.careflow.auth.mapper;

import com.careflow.auth.domain.entity.Role;
import com.careflow.auth.domain.entity.User;
import com.careflow.auth.dto.response.UserResponse;

import java.util.List;

public class UserMapper {
    public static UserResponse toResponse(User u) {
        List<String> roles = u.getRoles().stream().map(Role::getRoleCode).sorted().toList();
        return new UserResponse(
                u.getId(), u.getUsername(), u.getFullName(), u.getEmail(),
                u.getStatus(), u.getMustChangePassword(), roles,
                u.getCreatedAt(), u.getUpdatedAt()
        );
    }
}