package com.careflow.customer.web;

import com.careflow.customer.common.ApiResponse;
import com.careflow.customer.common.PageResponse;
import com.careflow.customer.dto.request.*;
import com.careflow.customer.dto.response.*;
import com.careflow.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CreateCustomerRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Customer created successfully", service.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Customer retrieved successfully", service.getById(id));
    }

    @GetMapping("/number/{customerNumber}")
    public ApiResponse<CustomerResponse> getByNumber(@PathVariable String customerNumber) {
        return ApiResponse.ok("Customer retrieved successfully", service.getByNumber(customerNumber));
    }

    @GetMapping
    public ApiResponse<PageResponse<CustomerSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long customerTypeId,
            @RequestParam(required = false) Long currencyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "customerName,asc") String sort) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Customers retrieved successfully",
                service.list(search, status, customerTypeId, currencyId, pageable));
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateCustomerRequest req) {
        return ApiResponse.ok("Customer updated successfully", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<CustomerResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest req) {
        return ApiResponse.ok("Customer status updated successfully", service.changeStatus(id, req));
    }
}