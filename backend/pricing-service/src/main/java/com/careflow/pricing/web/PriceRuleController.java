package com.careflow.pricing.web;

import com.careflow.pricing.common.ApiResponse;
import com.careflow.pricing.common.PageResponse;
import com.careflow.pricing.dto.request.ChangeStatusRequest;
import com.careflow.pricing.dto.request.PriceRuleRequest;
import com.careflow.pricing.dto.response.*;
import com.careflow.pricing.service.PriceRuleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class PriceRuleController {
    private final PriceRuleService service;
    public PriceRuleController(PriceRuleService service) { this.service = service; }

    @GetMapping("/price-rules")
    public ApiResponse<PageResponse<PriceRuleResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long priceBookId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveOn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "productName,asc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Price rules retrieved successfully",
                service.list(search, priceBookId, customerId, activeOnly, effectiveOn, p));
    }

    @GetMapping("/price-rules/{id}")
    public ApiResponse<PriceRuleResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Price rule retrieved successfully", service.getById(id));
    }

    @GetMapping("/price-rules/code/{ruleCode}")
    public ApiResponse<PriceRuleResponse> getByCode(@PathVariable String ruleCode) {
        return ApiResponse.ok("Price rule retrieved successfully", service.getByCode(ruleCode));
    }

    @PostMapping("/price-rules")
    public ResponseEntity<ApiResponse<PriceRuleResponse>> create(@Valid @RequestBody PriceRuleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Price rule created successfully", service.create(req)));
    }

    @PutMapping("/price-rules/{id}")
    public ApiResponse<PriceRuleResponse> update(@PathVariable Long id, @Valid @RequestBody PriceRuleRequest req) {
        return ApiResponse.ok("Price rule updated successfully", service.update(id, req));
    }

    @PatchMapping("/price-rules/{id}/status")
    public ApiResponse<PriceRuleResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest req) {
        return ApiResponse.ok("Price rule status updated successfully", service.changeStatus(id, req));
    }

    @GetMapping("/price-rules/{id}/history")
    public ApiResponse<List<PriceHistoryResponse>> history(@PathVariable Long id) {
        return ApiResponse.ok("Price history retrieved successfully", service.history(id));
    }

    @GetMapping("/pricing/resolve")
    public ApiResponse<ResolvedPriceResponse> resolve(
            @RequestParam Long productId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok("Price resolved successfully", service.resolve(productId, customerId, date));
    }

    @GetMapping("/pricing/summary")
    public ApiResponse<PricingSummaryCounts> summary() {
        return ApiResponse.ok("Pricing summary retrieved successfully", service.summary());
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }
}