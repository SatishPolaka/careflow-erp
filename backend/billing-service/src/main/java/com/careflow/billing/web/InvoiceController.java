package com.careflow.billing.web;

import com.careflow.billing.common.ApiResponse;
import com.careflow.billing.common.PageResponse;
import com.careflow.billing.dto.request.*;
import com.careflow.billing.dto.response.*;
import com.careflow.billing.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController {
    private final InvoiceService service;
    public InvoiceController(InvoiceService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<InvoiceResponse>> create(@Valid @RequestBody CreateInvoiceRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Invoice created successfully", service.create(req)));
    }

    @PostMapping("/from-order/{orderId}")
    public ResponseEntity<ApiResponse<InvoiceResponse>> createFromOrder(@PathVariable Long orderId,
                                                                        @Valid @RequestBody CreateInvoiceFromOrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Invoice created from order successfully", service.createFromOrder(orderId, req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<InvoiceResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Invoice retrieved successfully", service.getById(id));
    }

    @GetMapping("/number/{invoiceNumber}")
    public ApiResponse<InvoiceResponse> getByNumber(@PathVariable String invoiceNumber) {
        return ApiResponse.ok("Invoice retrieved successfully", service.getByNumber(invoiceNumber));
    }

    @GetMapping
    public ApiResponse<PageResponse<InvoiceSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "invoiceDate,desc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Invoices retrieved successfully", service.list(search, status, customerId, dateFrom, dateTo, p));
    }

    @PutMapping("/{id}")
    public ApiResponse<InvoiceResponse> update(@PathVariable Long id, @Valid @RequestBody CreateInvoiceRequest req) {
        return ApiResponse.ok("Invoice updated successfully", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<InvoiceResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeInvoiceStatusRequest req) {
        return ApiResponse.ok("Invoice status updated successfully", service.changeStatus(id, req));
    }

    @PostMapping("/{id}/payments")
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(@PathVariable Long id, @Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Payment recorded successfully", service.recordPayment(id, req)));
    }

    @GetMapping("/{id}/payments")
    public ApiResponse<List<PaymentResponse>> listPayments(@PathVariable Long id) {
        return ApiResponse.ok("Payments retrieved successfully", service.listPayments(id));
    }

    @GetMapping("/{id}/history")
    public ApiResponse<List<InvoiceStatusHistoryResponse>> history(@PathVariable Long id) {
        return ApiResponse.ok("Invoice history retrieved successfully", service.history(id));
    }

    @GetMapping("/summary")
    public ApiResponse<BillingSummaryCounts> summary() {
        return ApiResponse.ok("Billing summary retrieved successfully", service.summary());
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "desc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }
}