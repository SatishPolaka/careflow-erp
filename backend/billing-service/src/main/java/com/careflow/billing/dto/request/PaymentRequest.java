package com.careflow.billing.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentRequest {
    @NotNull private LocalDate paymentDate;
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 13, fraction = 2) private BigDecimal amount;
    @NotBlank @Pattern(regexp = "CASH|BANK|CARD|UPI|CHEQUE|OTHER") private String method;
    @Size(max = 50) private String referenceNo;
    @Size(max = 255) private String remarks;
    private Long createdBy;

    public LocalDate getPaymentDate() { return paymentDate; } public void setPaymentDate(LocalDate v) { this.paymentDate = v; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal v) { this.amount = v; }
    public String getMethod() { return method; } public void setMethod(String v) { this.method = v; }
    public String getReferenceNo() { return referenceNo; } public void setReferenceNo(String v) { this.referenceNo = v; }
    public String getRemarks() { return remarks; } public void setRemarks(String v) { this.remarks = v; }
    public Long getCreatedBy() { return createdBy; } public void setCreatedBy(Long v) { this.createdBy = v; }
}