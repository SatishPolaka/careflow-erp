package com.careflow.purchasing.web;

import com.careflow.purchasing.common.ApiResponse;
import com.careflow.purchasing.common.PageResponse;
import com.careflow.purchasing.dto.request.ChangePoStatusRequest;
import com.careflow.purchasing.dto.request.CreatePurchaseOrderRequest;
import com.careflow.purchasing.dto.request.CreateReceiptRequest;
import com.careflow.purchasing.dto.response.*;
import com.careflow.purchasing.service.GoodsReceiptService;
import com.careflow.purchasing.service.PurchaseOrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/purchase-orders")
public class PurchaseOrderController {
    private final PurchaseOrderService poService;
    private final GoodsReceiptService grService;

    public PurchaseOrderController(PurchaseOrderService poService, GoodsReceiptService grService) {
        this.poService = poService;
        this.grService = grService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PoResponse>> create(@Valid @RequestBody CreatePurchaseOrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Purchase order created successfully", poService.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<PoResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Purchase order retrieved successfully", poService.getById(id));
    }

    @GetMapping("/number/{poNumber}")
    public ApiResponse<PoResponse> getByNumber(@PathVariable String poNumber) {
        return ApiResponse.ok("Purchase order retrieved successfully", poService.getByNumber(poNumber));
    }

    @GetMapping
    public ApiResponse<PageResponse<PoSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "orderDate,desc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Purchase orders retrieved successfully",
                poService.list(search, status, supplierId, dateFrom, dateTo, p));
    }

    @PutMapping("/{id}")
    public ApiResponse<PoResponse> update(@PathVariable Long id, @Valid @RequestBody CreatePurchaseOrderRequest req) {
        return ApiResponse.ok("Purchase order updated successfully", poService.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<PoResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangePoStatusRequest req) {
        return ApiResponse.ok("Purchase order status updated successfully", poService.changeStatus(id, req));
    }

    @GetMapping("/{id}/history")
    public ApiResponse<List<PoStatusHistoryResponse>> history(@PathVariable Long id) {
        return ApiResponse.ok("Status history retrieved successfully", poService.history(id));
    }

    @PostMapping("/{id}/receipts")
    public ResponseEntity<ApiResponse<ReceiptResponse>> recordReceipt(
            @PathVariable Long id, @Valid @RequestBody CreateReceiptRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Goods receipt recorded successfully", grService.record(id, req)));
    }

    @GetMapping("/{id}/receipts")
    public ApiResponse<List<ReceiptResponse>> listReceipts(@PathVariable Long id) {
        return ApiResponse.ok("Goods receipts retrieved successfully", grService.listForPo(id));
    }

    @GetMapping("/summary")
    public ApiResponse<PoSummaryCounts> summary() {
        return ApiResponse.ok("PO summary retrieved successfully", poService.summary());
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "desc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }
}