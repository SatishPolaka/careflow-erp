package com.careflow.customer.dto.request;

import jakarta.validation.constraints.*;
public class BranchRequest {
    @NotBlank @Size(max = 30) private String branchCode;
    @NotBlank @Size(max = 150) private String branchName;
    @Size(max = 150) private String branchManager;
    @Size(max = 30) private String phone;
    @Email @Size(max = 150) private String email;
    private Long addressId;

    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public String getBranchManager() { return branchManager; }
    public void setBranchManager(String branchManager) { this.branchManager = branchManager; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Long getAddressId() { return addressId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }
}