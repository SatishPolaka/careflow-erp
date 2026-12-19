package com.careflow.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangeProductStatusRequest {
    @NotBlank
    @Pattern(regexp = "ACTIVE|INACTIVE|DISCONTINUED")
    private String productStatus;

    public String getProductStatus() { return productStatus; }
    public void setProductStatus(String productStatus) { this.productStatus = productStatus; }
}
