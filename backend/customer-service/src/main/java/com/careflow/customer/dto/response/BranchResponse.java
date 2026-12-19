package com.careflow.customer.dto.response;

public record BranchResponse(
    Long id, String branchCode, String branchName, String branchManager,
    String phone, String email, Long addressId, Boolean isActive
) {}