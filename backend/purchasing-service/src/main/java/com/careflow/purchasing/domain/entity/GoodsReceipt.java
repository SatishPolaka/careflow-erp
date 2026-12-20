package com.careflow.purchasing.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "goods_receipts")
public class GoodsReceipt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "gr_number", nullable = false, unique = true) private String grNumber;
    @Column(name = "purchase_order_id", nullable = false) private Long purchaseOrderId;
    @Column(name = "po_number", nullable = false) private String poNumber;
    @Column(name = "warehouse_id", nullable = false) private Long warehouseId;
    @Column(name = "warehouse_code", nullable = false) private String warehouseCode;
    @Column(name = "received_date", nullable = false) private LocalDate receivedDate;
    private String remarks;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    @Column(name = "created_by") private Long createdBy;

    @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GoodsReceiptItem> items = new ArrayList<>();

    public Long getId() { return id; }
    public String getGrNumber() { return grNumber; }
    public void setGrNumber(String v) { this.grNumber = v; }
    public Long getPurchaseOrderId() { return purchaseOrderId; }
    public void setPurchaseOrderId(Long v) { this.purchaseOrderId = v; }
    public String getPoNumber() { return poNumber; }
    public void setPoNumber(String v) { this.poNumber = v; }
    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long v) { this.warehouseId = v; }
    public String getWarehouseCode() { return warehouseCode; }
    public void setWarehouseCode(String v) { this.warehouseCode = v; }
    public LocalDate getReceivedDate() { return receivedDate; }
    public void setReceivedDate(LocalDate v) { this.receivedDate = v; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String v) { this.remarks = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long v) { this.createdBy = v; }
    public List<GoodsReceiptItem> getItems() { return items; }
}