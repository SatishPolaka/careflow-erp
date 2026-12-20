package com.careflow.pricing.dto.request;

import jakarta.validation.constraints.*;

public class CreatePriceBookRequest {
    @NotBlank @Size(min = 2, max = 100) private String bookName;
    @Size(max = 255) private String description;
    private Boolean isDefault;

    public String getBookName() { return bookName; } public void setBookName(String v) { this.bookName = v; }
    public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
    public Boolean getIsDefault() { return isDefault; } public void setIsDefault(Boolean v) { this.isDefault = v; }
}