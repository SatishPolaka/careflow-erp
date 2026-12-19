package com.careflow.customer.dto.request;

import jakarta.validation.constraints.*;
public class AddressRequest {
    @Size(max = 100) private String addressName;
    @NotBlank @Pattern(regexp = "BILLING|SHIPPING|BOTH") private String addressType;
    @NotBlank @Size(max = 255) private String addressLine1;
    @Size(max = 255) private String addressLine2;
    @NotBlank @Size(max = 100) private String city;
    @NotBlank @Size(max = 100) private String state;
    @NotBlank @Size(max = 100) private String country;
    @NotBlank @Size(max = 20) private String postalCode;
    private Boolean isDefault = false;

    public String getAddressName() { return addressName; }
    public void setAddressName(String addressName) { this.addressName = addressName; }
    public String getAddressType() { return addressType; }
    public void setAddressType(String addressType) { this.addressType = addressType; }
    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public Boolean getIsDefault() { return isDefault; }
    public void setIsDefault(Boolean isDefault) { this.isDefault = isDefault; }
}