package com.careflow.inventory.web;

import com.careflow.inventory.common.ApiResponse;
import com.careflow.inventory.dto.request.ChangeWarehouseStatusRequest;
import com.careflow.inventory.dto.request.CreateWarehouseRequest;
import com.careflow.inventory.dto.response.WarehouseResponse;
import com.careflow.inventory.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouses")
public class WarehouseController {
    private final WarehouseService service;
    public WarehouseController(WarehouseService service) { this.service = service; }

    @GetMapping
    public ApiResponse<List<WarehouseResponse>> list(@RequestParam(defaultValue = "true") boolean activeOnly) {
        return ApiResponse.ok("Warehouses retrieved successfully", service.list(activeOnly));
    }

    @GetMapping("/{id}")
    public ApiResponse<WarehouseResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Warehouse retrieved successfully", service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WarehouseResponse>> create(@Valid @RequestBody CreateWarehouseRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Warehouse created successfully", service.create(req)));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<WarehouseResponse> changeStatus(@PathVariable Long id,
                                                       @Valid @RequestBody ChangeWarehouseStatusRequest req) {
        return ApiResponse.ok("Warehouse status updated successfully", service.changeStatus(id, req));
    }
}