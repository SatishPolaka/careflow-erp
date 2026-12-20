package com.careflow.pricing.domain.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "price_books")
public class PriceBook {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "book_code", nullable = false, unique = true) private String bookCode;
    @Column(name = "book_name", nullable = false) private String bookName;
    private String description;
    @Column(name = "is_default", nullable = false) private Boolean isDefault = false;
    @Column(name = "is_active", nullable = false) private Boolean isActive = true;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public String getBookCode() { return bookCode; }
    public void setBookCode(String v) { this.bookCode = v; }
    public String getBookName() { return bookName; }
    public void setBookName(String v) { this.bookName = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public Boolean getIsDefault() { return isDefault; }
    public void setIsDefault(Boolean v) { this.isDefault = v; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean v) { this.isActive = v; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}