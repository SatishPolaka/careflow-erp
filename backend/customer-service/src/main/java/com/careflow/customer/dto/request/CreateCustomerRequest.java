package com.careflow.customer.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CreateCustomerRequest {
    @NotBlank @Size(min = 2, max = 200)
    private String customerName;

    @NotNull
    private Long customerTypeId;

    @NotNull
    private Long currencyId;

    @Size(max = 100)
    private String registrationNumber;

    @Size(max = 100)
    private String taxIdentificationNumber;

    @Email @Size(max = 150)
    private String primaryEmail;

    @Size(max = 30)
    private String primaryPhone;

    @Size(max = 255)
    private String website;

    @Size(max = 50)
    private String paymentTerms;

    @DecimalMin("0.0")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal creditLimit;

    private Long createdBy;

    // getters/setters
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Long getCustomerTypeId() { return customerTypeId; }
    public void setCustomerTypeId(Long customerTypeId) { this.customerTypeId = customerTypeId; }
    public Long getCurrencyId() { return currencyId; }
    public void setCurrencyId(Long currencyId) { this.currencyId = currencyId; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getTaxIdentificationNumber() { return taxIdentificationNumber; }
    public void setTaxIdentificationNumber(String taxIdentificationNumber) { this.taxIdentificationNumber = taxIdentificationNumber; }
    public String getPrimaryEmail() { return primaryEmail; }
    public void setPrimaryEmail(String primaryEmail) { this.primaryEmail = primaryEmail; }
    public String getPrimaryPhone() { return primaryPhone; }
    public void setPrimaryPhone(String primaryPhone) { this.primaryPhone = primaryPhone; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String paymentTerms) { this.paymentTerms = paymentTerms; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}