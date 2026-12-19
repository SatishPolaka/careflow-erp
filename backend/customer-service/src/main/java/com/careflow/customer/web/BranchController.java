package com.careflow.customer.web;

import com.careflow.customer.common.ApiResponse;
import com.careflow.customer.dto.request.BranchRequest;
import com.careflow.customer.dto.response.BranchResponse;
import com.careflow.customer.service.BranchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/branches")
public class BranchController {
    private final BranchService service;
    public BranchController(BranchService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<BranchResponse>> add(@PathVariable Long customerId, @Valid @RequestBody BranchRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Branch added successfully", service.add(customerId, req)));
    }

    @GetMapping
    public ApiResponse<List<BranchResponse>> list(@PathVariable Long customerId,
                                                  @RequestParam(defaultValue = "true") boolean activeOnly) {
        return ApiResponse.ok("Branches retrieved successfully", service.list(customerId, activeOnly));
    }

    @PutMapping("/{branchId}")
    public ApiResponse<BranchResponse> update(@PathVariable Long customerId, @PathVariable Long branchId,
                                              @Valid @RequestBody BranchRequest req) {
        return ApiResponse.ok("Branch updated successfully", service.update(customerId, branchId, req));
    }

    @DeleteMapping("/{branchId}")
    public ResponseEntity<Void> deactivate(@PathVariable Long customerId, @PathVariable Long branchId) {
        service.deactivate(customerId, branchId);
        return ResponseEntity.noContent().build();
    }
}