package com.careflow.pricing.web;

import com.careflow.pricing.common.ApiResponse;
import com.careflow.pricing.dto.request.ChangeStatusRequest;
import com.careflow.pricing.dto.request.CreatePriceBookRequest;
import com.careflow.pricing.dto.response.PriceBookResponse;
import com.careflow.pricing.service.PriceBookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/price-books")
public class PriceBookController {
    private final PriceBookService service;
    public PriceBookController(PriceBookService service) { this.service = service; }

    @GetMapping
    public ApiResponse<List<PriceBookResponse>> list(@RequestParam(defaultValue = "true") boolean activeOnly) {
        return ApiResponse.ok("Price books retrieved successfully", service.list(activeOnly));
    }

    @GetMapping("/{id}")
    public ApiResponse<PriceBookResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Price book retrieved successfully", service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PriceBookResponse>> create(@Valid @RequestBody CreatePriceBookRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Price book created successfully", service.create(req)));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<PriceBookResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest req) {
        return ApiResponse.ok("Price book status updated successfully", service.changeStatus(id, req));
    }
}