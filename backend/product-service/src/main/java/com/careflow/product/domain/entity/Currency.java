package com.careflow.product.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "currencies", schema = "customer_mgmt")
public class Currency {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "currency_code", nullable = false, length = 3, columnDefinition = "char(3)")
    private String currencyCode;
    @Column(name = "currency_name", nullable = false)
    private String currencyName;
    @Column(name = "currency_symbol", nullable = false, length = 5)
    private String currencySymbol;
    @Column(name = "decimal_places", nullable = false)
    private Short decimalPlaces = 2;
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public Long getId() { return id; }
    public String getCurrencyCode() { return currencyCode; }
    public String getCurrencyName() { return currencyName; }
    public String getCurrencySymbol() { return currencySymbol; }
    public Short getDecimalPlaces() { return decimalPlaces; }
    public Boolean getIsActive() { return isActive; }
}
