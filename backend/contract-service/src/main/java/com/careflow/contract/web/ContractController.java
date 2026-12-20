package com.careflow.contract.web;

import com.careflow.contract.common.ApiResponse;
import com.careflow.contract.common.PageResponse;
import com.careflow.contract.dto.request.ChangeContractStatusRequest;
import com.careflow.contract.dto.request.CreateContractRequest;
import com.careflow.contract.dto.response.*;
import com.careflow.contract.service.ContractService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/contracts")
public class ContractController {
    private final ContractService service;
    public ContractController(ContractService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<ContractResponse>> create(@Valid @RequestBody CreateContractRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Contract created successfully", service.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<ContractResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Contract retrieved successfully", service.getById(id));
    }

    @GetMapping("/number/{contractNumber}")
    public ApiResponse<ContractResponse> getByNumber(@PathVariable String contractNumber) {
        return ApiResponse.ok("Contract retrieved successfully", service.getByNumber(contractNumber));
    }

    @GetMapping
    public ApiResponse<PageResponse<ContractSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activeOn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate,desc") String sort) {
        Pageable p = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Contracts retrieved successfully", service.list(search, status, customerId, activeOn, p));
    }

    @PutMapping("/{id}")
    public ApiResponse<ContractResponse> update(@PathVariable Long id, @Valid @RequestBody CreateContractRequest req) {
        return ApiResponse.ok("Contract updated successfully", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ContractResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeContractStatusRequest req) {
        return ApiResponse.ok("Contract status updated successfully", service.changeStatus(id, req));
    }

    @GetMapping("/{id}/history")
    public ApiResponse<List<ContractStatusHistoryResponse>> history(@PathVariable Long id) {
        return ApiResponse.ok("Contract history retrieved successfully", service.history(id));
    }

    @GetMapping("/summary")
    public ApiResponse<ContractSummaryCounts> summary() {
        return ApiResponse.ok("Contract summary retrieved successfully", service.summary());
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "desc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }
}