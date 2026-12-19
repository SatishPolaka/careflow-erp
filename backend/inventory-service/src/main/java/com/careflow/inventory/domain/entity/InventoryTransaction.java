package com.careflow.inventory.domain.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "inventory_transactions")
public class InventoryTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_id", nullable = false) private Long productId;
    @Column(name = "product_code", nullable = false) private String productCode;
    @Column(name = "product_name", nullable = false) private String productName;
    @Column(name = "warehouse_id", nullable = false) private Long warehouseId;
    @Column(name = "warehouse_code", nullable = false) private String warehouseCode;
    @Column(name = "transaction_type", nullable = false) private String transactionType;
    @Column(name = "quantity_delta", nullable = false) private Integer quantityDelta;
    @Column(name = "quantity_after", nullable = false) private Integer quantityAfter;
    @Column(name = "reference_type") private String referenceType;
    @Column(name = "reference_id") private String referenceId;
    private String remarks;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    @Column(name = "created_by") private Long createdBy;

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public void setProductId(Long v) { this.productId = v; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String v) { this.productCode = v; }
    public String getProductName() { return productName; }
    public void setProductName(String v) { this.productName = v; }
    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long v) { this.warehouseId = v; }
    public String getWarehouseCode() { return warehouseCode; }
    public void setWarehouseCode(String v) { this.warehouseCode = v; }
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String v) { this.transactionType = v; }
    public Integer getQuantityDelta() { return quantityDelta; }
    public void setQuantityDelta(Integer v) { this.quantityDelta = v; }
    public Integer getQuantityAfter() { return quantityAfter; }
    public void setQuantityAfter(Integer v) { this.quantityAfter = v; }
    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String v) { this.referenceType = v; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String v) { this.referenceId = v; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String v) { this.remarks = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long v) { this.createdBy = v; }
}