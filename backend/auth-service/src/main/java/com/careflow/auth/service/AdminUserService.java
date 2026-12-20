package com.careflow.auth.service;

import com.careflow.auth.common.PageResponse;
import com.careflow.auth.common.exception.BusinessRuleException;
import com.careflow.auth.common.exception.ConflictException;
import com.careflow.auth.common.exception.ResourceNotFoundException;
import com.careflow.auth.domain.entity.Role;
import com.careflow.auth.domain.entity.User;
import com.careflow.auth.domain.repository.RoleRepository;
import com.careflow.auth.domain.repository.UserRepository;
import com.careflow.auth.dto.request.*;
import com.careflow.auth.dto.response.UserResponse;
import com.careflow.auth.mapper.UserMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AdminUserService {
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;

    public AdminUserService(UserRepository userRepo, RoleRepository roleRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(String search, String status, String roleCode, Pageable pageable) {
        Page<User> page = userRepo.search(search, status, roleCode, pageable);
        return new PageResponse<>(page.map(UserMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return UserMapper.toResponse(userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id)));
    }

    @Transactional
    public UserResponse create(CreateUserRequest req) {
        if (userRepo.findByUsername(req.getUsername()).isPresent())
            throw new ConflictException("Username already exists: " + req.getUsername());
        PasswordPolicy.validate(req.getPassword());

        Set<Role> roles = resolveRoles(req.getRoles());

        User u = new User();
        u.setUsername(req.getUsername());
        u.setFullName(req.getFullName());
        u.setEmail(req.getEmail());
        u.setPasswordHash(encoder.encode(req.getPassword()));
        u.setStatus("ACTIVE");
        u.setMustChangePassword(req.getMustChangePassword() == null ? true : req.getMustChangePassword());
        u.getRoles().addAll(roles);
        return UserMapper.toResponse(userRepo.save(u));
    }

    @Transactional
    public UserResponse changeStatus(Long id, UpdateUserStatusRequest req, String currentUsername) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        if (u.getUsername().equals(currentUsername))
            throw new BusinessRuleException("Cannot change your own status");
        if ("INACTIVE".equals(req.getStatus()) && isLastActiveAdmin(u))
            throw new BusinessRuleException("Cannot deactivate the last remaining admin");
        u.setStatus(req.getStatus());
        return UserMapper.toResponse(userRepo.save(u));
    }

    @Transactional
    public UserResponse replaceRoles(Long id, UpdateUserRolesRequest req) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        Set<Role> newRoles = resolveRoles(req.getRoles());
        boolean losesAdmin = u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getRoleCode()))
                && newRoles.stream().noneMatch(r -> "ADMIN".equals(r.getRoleCode()));
        if (losesAdmin && isLastActiveAdmin(u))
            throw new BusinessRuleException("Cannot remove ADMIN role from the last remaining admin");
        u.getRoles().clear();
        u.getRoles().addAll(newRoles);
        return UserMapper.toResponse(userRepo.save(u));
    }

    @Transactional
    public void resetPassword(Long id, ResetPasswordRequest req) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        PasswordPolicy.validate(req.getNewPassword());
        u.setPasswordHash(encoder.encode(req.getNewPassword()));
        u.setMustChangePassword(req.getMustChangePassword() == null ? true : req.getMustChangePassword());
        userRepo.save(u);
    }

    private Set<Role> resolveRoles(List<String> codes) {
        Set<Role> out = new HashSet<>();
        for (String code : codes) {
            Role r = roleRepo.findByRoleCode(code)
                    .orElseThrow(() -> new BusinessRuleException("Invalid role code: " + code));
            out.add(r);
        }
        return out;
    }

    private boolean isLastActiveAdmin(User u) {
        if (u.getRoles().stream().noneMatch(r -> "ADMIN".equals(r.getRoleCode()))) return false;
        return userRepo.countByRoles_RoleCodeAndStatus("ADMIN", "ACTIVE") <= 1;
    }
}