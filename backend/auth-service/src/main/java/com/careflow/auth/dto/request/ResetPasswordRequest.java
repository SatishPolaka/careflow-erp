package com.careflow.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {
    @NotBlank @Size(min = 8, max = 100) private String newPassword;
    private Boolean mustChangePassword;

    public String getNewPassword() { return newPassword; } public void setNewPassword(String v) { this.newPassword = v; }
    public Boolean getMustChangePassword() { return mustChangePassword; } public void setMustChangePassword(Boolean v) { this.mustChangePassword = v; }
}