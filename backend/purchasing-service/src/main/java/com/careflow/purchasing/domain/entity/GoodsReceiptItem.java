package com.careflow.purchasing.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "goods_receipt_items")
public class GoodsReceiptItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goods_receipt_id", nullable = false)
    private GoodsReceipt goodsReceipt;
    @Column(name = "purchase_order_item_id", nullable = false) private Long purchaseOrderItemId;
    @Column(name = "product_id", nullable = false) private Long productId;
    @Column(name = "product_code", nullable = false) private String productCode;
    @Column(name = "product_name", nullable = false) private String productName;
    @Column(name = "quantity_received", nullable = false) private Integer quantityReceived;

    public Long getId() { return id; }
    public GoodsReceipt getGoodsReceipt() { return goodsReceipt; }
    public void setGoodsReceipt(GoodsReceipt v) { this.goodsReceipt = v; }
    public Long getPurchaseOrderItemId() { return purchaseOrderItemId; }
    public void setPurchaseOrderItemId(Long v) { this.purchaseOrderItemId = v; }
    public Long getProductId() { return productId; }
    public void setProductId(Long v) { this.productId = v; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String v) { this.productCode = v; }
    public String getProductName() { return productName; }
    public void setProductName(String v) { this.productName = v; }
    public Integer getQuantityReceived() { return quantityReceived; }
    public void setQuantityReceived(Integer v) { this.quantityReceived = v; }
}