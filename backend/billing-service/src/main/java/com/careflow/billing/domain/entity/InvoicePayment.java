package com.careflow.billing.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "invoice_payments")
public class InvoicePayment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "payment_receipt_number", nullable = false, unique = true) private String paymentReceiptNumber;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;
    @Column(name = "payment_date", nullable = false) private LocalDate paymentDate;
    @Column(nullable = false) private BigDecimal amount;
    @Column(nullable = false) private String method;
    @Column(name = "reference_no") private String referenceNo;
    private String remarks;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    @Column(name = "created_by") private Long createdBy;

    public Long getId() { return id; }
    public String getPaymentReceiptNumber() { return paymentReceiptNumber; }
    public void setPaymentReceiptNumber(String v) { this.paymentReceiptNumber = v; }
    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice v) { this.invoice = v; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate v) { this.paymentDate = v; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal v) { this.amount = v; }
    public String getMethod() { return method; }
    public void setMethod(String v) { this.method = v; }
    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String v) { this.referenceNo = v; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String v) { this.remarks = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long v) { this.createdBy = v; }
}