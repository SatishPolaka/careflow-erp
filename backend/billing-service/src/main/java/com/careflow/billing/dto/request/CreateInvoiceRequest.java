package com.careflow.billing.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public class CreateInvoiceRequest {
    @NotNull @Positive private Long customerId;
    @NotBlank private String customerName;
    private Long orderId;
    private String orderNumber;
    @NotNull private LocalDate invoiceDate;
    private LocalDate dueDate;
    @Size(max = 500) private String notes;
    private Long createdBy;

    @NotEmpty @Valid
    private List<InvoiceItemRequest> items;

    public Long getCustomerId() { return customerId; } public void setCustomerId(Long v) { this.customerId = v; }
    public String getCustomerName() { return customerName; } public void setCustomerName(String v) { this.customerName = v; }
    public Long getOrderId() { return orderId; } public void setOrderId(Long v) { this.orderId = v; }
    public String getOrderNumber() { return orderNumber; } public void setOrderNumber(String v) { this.orderNumber = v; }
    public LocalDate getInvoiceDate() { return invoiceDate; } public void setInvoiceDate(LocalDate v) { this.invoiceDate = v; }
    public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
    public String getNotes() { return notes; } public void setNotes(String v) { this.notes = v; }
    public Long getCreatedBy() { return createdBy; } public void setCreatedBy(Long v) { this.createdBy = v; }
    public List<InvoiceItemRequest> getItems() { return items; } public void setItems(List<InvoiceItemRequest> v) { this.items = v; }
}