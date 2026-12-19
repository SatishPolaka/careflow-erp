package com.careflow.inventory.web;

import com.careflow.inventory.common.ApiResponse;
import com.careflow.inventory.common.PageResponse;
import com.careflow.inventory.dto.request.AdjustmentRequest;
import com.careflow.inventory.dto.request.OpeningStockRequest;
import com.careflow.inventory.dto.response.InventorySummaryResponse;
import com.careflow.inventory.dto.response.InventoryTransactionResponse;
import com.careflow.inventory.dto.response.StockBalanceResponse;
import com.careflow.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    private final InventoryService service;
    public InventoryController(InventoryService service) { this.service = service; }

    @GetMapping("/stock")
    public ApiResponse<PageResponse<StockBalanceResponse>> listStock(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(defaultValue = "false") boolean lowStockOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "productName,asc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Stock retrieved successfully", service.listStock(search, warehouseId, lowStockOnly, p));
    }

    @GetMapping("/stock/{productId}/{warehouseId}")
    public ApiResponse<StockBalanceResponse> getStock(@PathVariable Long productId, @PathVariable Long warehouseId) {
        return ApiResponse.ok("Stock retrieved successfully", service.getStockRow(productId, warehouseId));
    }

    @PostMapping("/stock/opening")
    public ResponseEntity<ApiResponse<StockBalanceResponse>> recordOpening(@Valid @RequestBody OpeningStockRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Opening stock recorded successfully", service.recordOpening(req)));
    }

    @PostMapping("/adjustments")
    public ApiResponse<StockBalanceResponse> adjust(@Valid @RequestBody AdjustmentRequest req) {
        return ApiResponse.ok("Stock adjusted successfully", service.adjust(req));
    }

    @GetMapping("/transactions")
    public ApiResponse<PageResponse<InventoryTransactionResponse>> listTransactions(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String transactionType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Transactions retrieved successfully",
                service.listTransactions(productId, warehouseId, transactionType, p));
    }

    @GetMapping("/summary")
    public ApiResponse<InventorySummaryResponse> summary() {
        return ApiResponse.ok("Inventory summary retrieved successfully", service.summary());
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }
}