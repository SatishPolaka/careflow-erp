package com.careflow.customer.dto.response;

public record AddressResponse(
    Long id, String addressName, String addressType, String addressLine1, String addressLine2,
    String city, String state, String country, String postalCode, Boolean isDefault, Boolean isActive
) {}