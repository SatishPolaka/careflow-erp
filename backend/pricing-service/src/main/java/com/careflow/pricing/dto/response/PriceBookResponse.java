package com.careflow.pricing.dto.response;

public record PriceBookResponse(
    Long id, String bookCode, String bookName, String description, Boolean isDefault, Boolean isActive
) {}