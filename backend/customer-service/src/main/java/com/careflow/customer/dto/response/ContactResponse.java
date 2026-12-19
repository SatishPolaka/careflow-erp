package com.careflow.customer.dto.response;

public record ContactResponse(
    Long id, String contactName, String designation, String department,
    String email, String phone, String contactType, Boolean isPrimary, Boolean isActive
) {}