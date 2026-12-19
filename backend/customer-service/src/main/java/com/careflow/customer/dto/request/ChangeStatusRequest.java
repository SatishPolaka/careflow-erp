package com.careflow.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangeStatusRequest {
    @NotBlank
    @Pattern(regexp = "ACTIVE|INACTIVE|SUSPENDED")
    private String accountStatus;

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
}