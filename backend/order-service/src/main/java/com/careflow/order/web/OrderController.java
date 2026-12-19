package com.careflow.order.web;

import com.careflow.order.common.ApiResponse;
import com.careflow.order.common.PageResponse;
import com.careflow.order.dto.request.ChangeOrderStatusRequest;
import com.careflow.order.dto.request.CreateOrderRequest;
import com.careflow.order.dto.response.*;
import com.careflow.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> create(@Valid @RequestBody CreateOrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order created successfully", service.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Order retrieved successfully", service.getById(id));
    }

    @GetMapping("/number/{orderNumber}")
    public ApiResponse<OrderResponse> getByNumber(@PathVariable String orderNumber) {
        return ApiResponse.ok("Order retrieved successfully", service.getByNumber(orderNumber));
    }

    @GetMapping
    public ApiResponse<PageResponse<OrderSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "orderDate,desc") String sort) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Orders retrieved successfully",
                service.list(search, status, customerId, dateFrom, dateTo, pageable));
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "desc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }

    @PutMapping("/{id}")
    public ApiResponse<OrderResponse> update(@PathVariable Long id, @Valid @RequestBody CreateOrderRequest req) {
        return ApiResponse.ok("Order updated successfully", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<OrderResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeOrderStatusRequest req) {
        return ApiResponse.ok("Order status updated successfully", service.changeStatus(id, req));
    }

    @GetMapping("/{id}/history")
    public ApiResponse<List<OrderStatusHistoryResponse>> history(@PathVariable Long id) {
        return ApiResponse.ok("Order history retrieved successfully", service.history(id));
    }

    @GetMapping("/summary")
    public ApiResponse<OrderSummaryCounts> summary() {
        return ApiResponse.ok("Order summary retrieved successfully", service.summary());
    }
}