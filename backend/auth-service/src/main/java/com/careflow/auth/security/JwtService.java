package com.careflow.auth.security;

import com.careflow.auth.domain.entity.Role;
import com.careflow.auth.domain.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirySeconds;

    public JwtService(@Value("${careflow.auth.jwt-secret}") String secret,
                      @Value("${careflow.auth.jwt-expiry-seconds:28800}") long expirySeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirySeconds = expirySeconds;
    }

    public String generate(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getRoleCode).toList();
        Date now = new Date();
        Date exp = new Date(now.getTime() + expirySeconds * 1000);
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .claim("roles", roles)
                .claim("fullName", user.getFullName())
                .issuedAt(now)
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    public long getExpirySeconds() { return expirySeconds; }
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}