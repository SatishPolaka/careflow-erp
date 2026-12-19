package com.careflow.product.web;

import com.careflow.product.common.ApiResponse;
import com.careflow.product.common.PageResponse;
import com.careflow.product.dto.request.*;
import com.careflow.product.dto.response.*;
import com.careflow.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody CreateProductRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created successfully", service.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Product retrieved successfully", service.getById(id));
    }

    @GetMapping("/code/{productCode}")
    public ApiResponse<ProductResponse> getByCode(@PathVariable String productCode) {
        return ApiResponse.ok("Product retrieved successfully", service.getByCode(productCode));
    }

    @GetMapping
    public ApiResponse<PageResponse<ProductSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long uomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "productName,asc") String sort) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Products retrieved successfully", service.list(search, status, categoryId, uomId, pageable));
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest req) {
        return ApiResponse.ok("Product updated successfully", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ProductResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeProductStatusRequest req) {
        return ApiResponse.ok("Product status updated successfully", service.changeStatus(id, req));
    }
}
