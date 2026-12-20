package com.careflow.purchasing.dto.request;

import jakarta.validation.constraints.*;

public class SupplierRequest {
    @NotBlank @Size(min = 2, max = 200) private String supplierName;
    @Size(max = 150) private String contactPerson;
    @Email @Size(max = 150) private String email;
    @Size(max = 30) private String phone;
    @Size(max = 255) private String addressLine1;
    @Size(max = 100) private String city;
    @Size(max = 100) private String state;
    @Size(max = 100) private String country;
    @Size(max = 20) private String postalCode;
    @Size(max = 50) private String paymentTerms;
    @Size(max = 100) private String taxId;

    public String getSupplierName() { return supplierName; } public void setSupplierName(String v) { this.supplierName = v; }
    public String getContactPerson() { return contactPerson; } public void setContactPerson(String v) { this.contactPerson = v; }
    public String getEmail() { return email; } public void setEmail(String v) { this.email = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { this.phone = v; }
    public String getAddressLine1() { return addressLine1; } public void setAddressLine1(String v) { this.addressLine1 = v; }
    public String getCity() { return city; } public void setCity(String v) { this.city = v; }
    public String getState() { return state; } public void setState(String v) { this.state = v; }
    public String getCountry() { return country; } public void setCountry(String v) { this.country = v; }
    public String getPostalCode() { return postalCode; } public void setPostalCode(String v) { this.postalCode = v; }
    public String getPaymentTerms() { return paymentTerms; } public void setPaymentTerms(String v) { this.paymentTerms = v; }
    public String getTaxId() { return taxId; } public void setTaxId(String v) { this.taxId = v; }
}