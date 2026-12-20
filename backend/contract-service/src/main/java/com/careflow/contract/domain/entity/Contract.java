package com.careflow.contract.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contracts")
public class Contract {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "contract_number", nullable = false, unique = true) private String contractNumber;
    @Column(name = "customer_id", nullable = false) private Long customerId;
    @Column(name = "customer_name", nullable = false) private String customerName;
    @Column(name = "contract_name", nullable = false) private String contractName;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date", nullable = false) private LocalDate endDate;
    @Column(nullable = false) private String status = "DRAFT";
    @Column(name = "volume_discount_percentage", nullable = false) private BigDecimal volumeDiscountPercentage = BigDecimal.ZERO;
    @Column(name = "min_order_value", nullable = false) private BigDecimal minOrderValue = BigDecimal.ZERO;
    @Column(name = "payment_terms") private String paymentTerms;
    private String notes;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;
    @Column(name = "created_by") private Long createdBy;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContractItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContractStatusHistory> statusHistory = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (status == null) status = "DRAFT";
        if (volumeDiscountPercentage == null) volumeDiscountPercentage = BigDecimal.ZERO;
        if (minOrderValue == null) minOrderValue = BigDecimal.ZERO;
    }
    @PreUpdate
    public void preUpdate() { updatedAt = OffsetDateTime.now(); }

    public Long getId() { return id; }
    public String getContractNumber() { return contractNumber; }
    public void setContractNumber(String v) { this.contractNumber = v; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long v) { this.customerId = v; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String v) { this.customerName = v; }
    public String getContractName() { return contractName; }
    public void setContractName(String v) { this.contractName = v; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate v) { this.startDate = v; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate v) { this.endDate = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public BigDecimal getVolumeDiscountPercentage() { return volumeDiscountPercentage; }
    public void setVolumeDiscountPercentage(BigDecimal v) { this.volumeDiscountPercentage = v; }
    public BigDecimal getMinOrderValue() { return minOrderValue; }
    public void setMinOrderValue(BigDecimal v) { this.minOrderValue = v; }
    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String v) { this.paymentTerms = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { this.notes = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long v) { this.createdBy = v; }
    public List<ContractItem> getItems() { return items; }
    public List<ContractStatusHistory> getStatusHistory() { return statusHistory; }
}