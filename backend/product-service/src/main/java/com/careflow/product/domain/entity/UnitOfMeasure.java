package com.careflow.product.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "units_of_measure")
public class UnitOfMeasure {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "uom_code", nullable = false, unique = true)
    private String uomCode;
    @Column(name = "uom_name", nullable = false)
    private String uomName;
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public Long getId() { return id; }
    public String getUomCode() { return uomCode; }
    public String getUomName() { return uomName; }
    public Boolean getIsActive() { return isActive; }
}
