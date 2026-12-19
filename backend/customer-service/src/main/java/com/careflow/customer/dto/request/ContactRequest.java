package com.careflow.customer.dto.request;

import jakarta.validation.constraints.*;
public class ContactRequest {
    @NotBlank @Size(max = 150)
    private String contactName;
    @Size(max = 100) private String designation;
    @Size(max = 100) private String department;
    @Email @Size(max = 150) private String email;
    @Size(max = 30) private String phone;
    @NotBlank @Pattern(regexp = "PURCHASE|FINANCE|OPERATIONS|PRIMARY|OTHER")
    private String contactType;
    private Boolean isPrimary = false;

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getContactType() { return contactType; }
    public void setContactType(String contactType) { this.contactType = contactType; }
    public Boolean getIsPrimary() { return isPrimary; }
    public void setIsPrimary(Boolean isPrimary) { this.isPrimary = isPrimary; }
}