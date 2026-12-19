package com.careflow.inventory.dto.request;

import jakarta.validation.constraints.*;

public class CreateWarehouseRequest {
    @NotBlank @Size(min = 2, max = 150)
    private String warehouseName;
    @Size(max = 100) private String city;
    @Size(max = 100) private String state;
    @Size(max = 100) private String country;

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String v) { this.warehouseName = v; }
    public String getCity() { return city; }
    public void setCity(String v) { this.city = v; }
    public String getState() { return state; }
    public void setState(String v) { this.state = v; }
    public String getCountry() { return country; }
    public void setCountry(String v) { this.country = v; }
}