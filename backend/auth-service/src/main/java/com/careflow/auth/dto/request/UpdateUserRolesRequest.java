package com.careflow.auth.dto.request;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class UpdateUserRolesRequest {
    @NotEmpty private List<String> roles;
    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> v) { this.roles = v; }
}