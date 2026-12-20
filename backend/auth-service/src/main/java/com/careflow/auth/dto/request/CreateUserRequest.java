package com.careflow.auth.dto.request;

import jakarta.validation.constraints.*;
import java.util.List;

public class CreateUserRequest {
    @NotBlank @Size(min = 3, max = 50) private String username;
    @NotBlank @Size(min = 2, max = 150) private String fullName;
    @Email @Size(max = 150) private String email;
    @NotBlank @Size(min = 8, max = 100) private String password;
    @NotEmpty private List<String> roles;
    private Boolean mustChangePassword;

    public String getUsername() { return username; } public void setUsername(String v) { this.username = v; }
    public String getFullName() { return fullName; } public void setFullName(String v) { this.fullName = v; }
    public String getEmail() { return email; } public void setEmail(String v) { this.email = v; }
    public String getPassword() { return password; } public void setPassword(String v) { this.password = v; }
    public List<String> getRoles() { return roles; } public void setRoles(List<String> v) { this.roles = v; }
    public Boolean getMustChangePassword() { return mustChangePassword; } public void setMustChangePassword(Boolean v) { this.mustChangePassword = v; }
}