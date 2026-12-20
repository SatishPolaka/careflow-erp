package com.careflow.purchasing.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "po_number", nullable = false, unique = true) private String poNumber;
    @Column(name = "supplier_id", nullable = false) private Long supplierId;
    @Column(name = "supplier_name", nullable = false) private String supplierName;
    @Column(name = "currency_code", nullable = false, length = 3, columnDefinition = "char(3)")
    private String currencyCode = "INR";
    @Column(name = "order_date", nullable = false) private LocalDate orderDate;
    @Column(name = "expected_delivery_date") private LocalDate expectedDeliveryDate;
    @Column(nullable = false) private String status = "DRAFT";
    @Column(nullable = false) private BigDecimal subtotal = BigDecimal.ZERO;
    @Column(name = "tax_total", nullable = false) private BigDecimal taxTotal = BigDecimal.ZERO;
    @Column(name = "grand_total", nullable = false) private BigDecimal grandTotal = BigDecimal.ZERO;
    private String notes;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;
    @Column(name = "created_by") private Long createdBy;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PoStatusHistory> statusHistory = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (status == null) status = "DRAFT";
        if (currencyCode == null) currencyCode = "INR";
        if (subtotal == null) subtotal = BigDecimal.ZERO;
        if (taxTotal == null) taxTotal = BigDecimal.ZERO;
        if (grandTotal == null) grandTotal = BigDecimal.ZERO;
    }
    @PreUpdate
    public void preUpdate() { updatedAt = OffsetDateTime.now(); }

    public Long getId() { return id; }
    public String getPoNumber() { return poNumber; }
    public void setPoNumber(String v) { this.poNumber = v; }
    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long v) { this.supplierId = v; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String v) { this.supplierName = v; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String v) { this.currencyCode = v; }
    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate v) { this.orderDate = v; }
    public LocalDate getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public void setExpectedDeliveryDate(LocalDate v) { this.expectedDeliveryDate = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal v) { this.subtotal = v; }
    public BigDecimal getTaxTotal() { return taxTotal; }
    public void setTaxTotal(BigDecimal v) { this.taxTotal = v; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal v) { this.grandTotal = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { this.notes = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long v) { this.createdBy = v; }
    public List<PurchaseOrderItem> getItems() { return items; }
    public List<PoStatusHistory> getStatusHistory() { return statusHistory; }
}