package com.careflow.auth.service;

import com.careflow.auth.common.exception.BusinessRuleException;
import com.careflow.auth.common.exception.ForbiddenException;
import com.careflow.auth.common.exception.UnauthorizedException;
import com.careflow.auth.domain.entity.User;
import com.careflow.auth.domain.repository.UserRepository;
import com.careflow.auth.dto.request.ChangePasswordRequest;
import com.careflow.auth.dto.request.LoginRequest;
import com.careflow.auth.dto.response.LoginResponse;
import com.careflow.auth.dto.response.UserResponse;
import com.careflow.auth.mapper.UserMapper;
import com.careflow.auth.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository userRepo, PasswordEncoder encoder, JwtService jwt) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        User u = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));
        if (!encoder.matches(req.getPassword(), u.getPasswordHash()))
            throw new UnauthorizedException("Invalid username or password");
        if (!"ACTIVE".equalsIgnoreCase(u.getStatus()))
            throw new ForbiddenException("Account is inactive");

        String token = jwt.generate(u);
        return new LoginResponse(token, "Bearer", jwt.getExpirySeconds(), UserMapper.toResponse(u));
    }

    @Transactional(readOnly = true)
    public UserResponse me(String username) {
        User u = userRepo.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        return UserMapper.toResponse(u);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest req) {
        User u = userRepo.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        if (!encoder.matches(req.getCurrentPassword(), u.getPasswordHash()))
            throw new UnauthorizedException("Current password is incorrect");
        PasswordPolicy.validate(req.getNewPassword());
        if (encoder.matches(req.getNewPassword(), u.getPasswordHash()))
            throw new BusinessRuleException("New password must differ from current");
        u.setPasswordHash(encoder.encode(req.getNewPassword()));
        u.setMustChangePassword(false);
        userRepo.save(u);
    }
}