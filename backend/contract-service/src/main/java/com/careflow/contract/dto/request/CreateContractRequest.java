package com.careflow.contract.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CreateContractRequest {
    @NotNull @Positive private Long customerId;
    @NotBlank private String customerName;
    @NotBlank @Size(min = 2, max = 200) private String contractName;
    @NotNull private LocalDate startDate;
    @NotNull private LocalDate endDate;
    @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) private BigDecimal volumeDiscountPercentage;
    @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) private BigDecimal minOrderValue;
    @Size(max = 50) private String paymentTerms;
    @Size(max = 500) private String notes;
    private Long createdBy;

    @Valid private List<ContractItemRequest> items;

    public Long getCustomerId() { return customerId; } public void setCustomerId(Long v) { this.customerId = v; }
    public String getCustomerName() { return customerName; } public void setCustomerName(String v) { this.customerName = v; }
    public String getContractName() { return contractName; } public void setContractName(String v) { this.contractName = v; }
    public LocalDate getStartDate() { return startDate; } public void setStartDate(LocalDate v) { this.startDate = v; }
    public LocalDate getEndDate() { return endDate; } public void setEndDate(LocalDate v) { this.endDate = v; }
    public BigDecimal getVolumeDiscountPercentage() { return volumeDiscountPercentage; } public void setVolumeDiscountPercentage(BigDecimal v) { this.volumeDiscountPercentage = v; }
    public BigDecimal getMinOrderValue() { return minOrderValue; } public void setMinOrderValue(BigDecimal v) { this.minOrderValue = v; }
    public String getPaymentTerms() { return paymentTerms; } public void setPaymentTerms(String v) { this.paymentTerms = v; }
    public String getNotes() { return notes; } public void setNotes(String v) { this.notes = v; }
    public Long getCreatedBy() { return createdBy; } public void setCreatedBy(Long v) { this.createdBy = v; }
    public List<ContractItemRequest> getItems() { return items; } public void setItems(List<ContractItemRequest> v) { this.items = v; }
}