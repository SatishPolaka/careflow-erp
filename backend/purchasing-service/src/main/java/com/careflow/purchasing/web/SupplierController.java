package com.careflow.purchasing.web;

import com.careflow.purchasing.common.ApiResponse;
import com.careflow.purchasing.common.PageResponse;
import com.careflow.purchasing.dto.request.ChangeSupplierStatusRequest;
import com.careflow.purchasing.dto.request.SupplierRequest;
import com.careflow.purchasing.dto.response.SupplierResponse;
import com.careflow.purchasing.dto.response.SupplierSummaryResponse;
import com.careflow.purchasing.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/suppliers")
public class SupplierController {
    private final SupplierService service;
    public SupplierController(SupplierService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<SupplierResponse>> create(@Valid @RequestBody SupplierRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Supplier created successfully", service.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<SupplierResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Supplier retrieved successfully", service.getById(id));
    }

    @GetMapping("/number/{supplierNumber}")
    public ApiResponse<SupplierResponse> getByNumber(@PathVariable String supplierNumber) {
        return ApiResponse.ok("Supplier retrieved successfully", service.getByNumber(supplierNumber));
    }

    @GetMapping
    public ApiResponse<PageResponse<SupplierSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "supplierName,asc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Suppliers retrieved successfully", service.list(search, status, p));
    }

    @PutMapping("/{id}")
    public ApiResponse<SupplierResponse> update(@PathVariable Long id, @Valid @RequestBody SupplierRequest req) {
        return ApiResponse.ok("Supplier updated successfully", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<SupplierResponse> changeStatus(@PathVariable Long id,
                                                      @Valid @RequestBody ChangeSupplierStatusRequest req) {
        return ApiResponse.ok("Supplier status updated successfully", service.changeStatus(id, req));
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }
}