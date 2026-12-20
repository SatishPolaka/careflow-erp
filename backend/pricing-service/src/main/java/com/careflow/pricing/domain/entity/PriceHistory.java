package com.careflow.pricing.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "price_history")
public class PriceHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "price_rule_id", nullable = false) private Long priceRuleId;
    @Column(name = "old_unit_price") private BigDecimal oldUnitPrice;
    @Column(name = "new_unit_price") private BigDecimal newUnitPrice;
    @Column(name = "old_discount") private BigDecimal oldDiscount;
    @Column(name = "new_discount") private BigDecimal newDiscount;
    private String reason;
    @Column(name = "changed_at", nullable = false) private OffsetDateTime changedAt = OffsetDateTime.now();
    @Column(name = "changed_by") private Long changedBy;

    public Long getId() { return id; }
    public Long getPriceRuleId() { return priceRuleId; }
    public void setPriceRuleId(Long v) { this.priceRuleId = v; }
    public BigDecimal getOldUnitPrice() { return oldUnitPrice; }
    public void setOldUnitPrice(BigDecimal v) { this.oldUnitPrice = v; }
    public BigDecimal getNewUnitPrice() { return newUnitPrice; }
    public void setNewUnitPrice(BigDecimal v) { this.newUnitPrice = v; }
    public BigDecimal getOldDiscount() { return oldDiscount; }
    public void setOldDiscount(BigDecimal v) { this.oldDiscount = v; }
    public BigDecimal getNewDiscount() { return newDiscount; }
    public void setNewDiscount(BigDecimal v) { this.newDiscount = v; }
    public String getReason() { return reason; }
    public void setReason(String v) { this.reason = v; }
    public OffsetDateTime getChangedAt() { return changedAt; }
    public Long getChangedBy() { return changedBy; }
    public void setChangedBy(Long v) { this.changedBy = v; }
}