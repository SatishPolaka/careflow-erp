package com.careflow.billing.domain.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "invoice_status_history")
public class InvoiceStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;
    @Column(name = "from_status") private String fromStatus;
    @Column(name = "to_status", nullable = false) private String toStatus;
    private String remarks;
    @Column(name = "changed_at", nullable = false) private OffsetDateTime changedAt = OffsetDateTime.now();
    @Column(name = "changed_by") private Long changedBy;

    public Long getId() { return id; }
    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice v) { this.invoice = v; }
    public String getFromStatus() { return fromStatus; }
    public void setFromStatus(String v) { this.fromStatus = v; }
    public String getToStatus() { return toStatus; }
    public void setToStatus(String v) { this.toStatus = v; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String v) { this.remarks = v; }
    public OffsetDateTime getChangedAt() { return changedAt; }
    public Long getChangedBy() { return changedBy; }
    public void setChangedBy(Long v) { this.changedBy = v; }
}