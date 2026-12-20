package com.careflow.billing.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class CreateInvoiceFromOrderRequest {
    @NotNull private LocalDate invoiceDate;
    private LocalDate dueDate;
    @Size(max = 500) private String notes;
    private Long createdBy;

    public LocalDate getInvoiceDate() { return invoiceDate; } public void setInvoiceDate(LocalDate v) { this.invoiceDate = v; }
    public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
    public String getNotes() { return notes; } public void setNotes(String v) { this.notes = v; }
    public Long getCreatedBy() { return createdBy; } public void setCreatedBy(Long v) { this.createdBy = v; }
}