package com.careflow.contract.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "contract_items")
public class ContractItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;
    @Column(name = "product_id", nullable = false) private Long productId;
    @Column(name = "product_code", nullable = false) private String productCode;
    @Column(name = "product_name", nullable = false) private String productName;
    @Column(name = "unit_price", nullable = false) private BigDecimal unitPrice;
    @Column(name = "max_quantity") private Integer maxQuantity;

    public Long getId() { return id; }
    public Contract getContract() { return contract; }
    public void setContract(Contract v) { this.contract = v; }
    public Long getProductId() { return productId; }
    public void setProductId(Long v) { this.productId = v; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String v) { this.productCode = v; }
    public String getProductName() { return productName; }
    public void setProductName(String v) { this.productName = v; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal v) { this.unitPrice = v; }
    public Integer getMaxQuantity() { return maxQuantity; }
    public void setMaxQuantity(Integer v) { this.maxQuantity = v; }
}