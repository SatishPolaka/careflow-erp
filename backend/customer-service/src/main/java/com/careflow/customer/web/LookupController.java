package com.careflow.customer.web;

import com.careflow.customer.common.ApiResponse;
import com.careflow.customer.dto.response.*;
import com.careflow.customer.service.LookupService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lookups")
public class LookupController {
    private final LookupService service;
    public LookupController(LookupService service) { this.service = service; }

    @GetMapping("/customer-types")
    public ApiResponse<List<CustomerTypeResponse>> customerTypes() {
        return ApiResponse.ok("Customer types retrieved successfully", service.customerTypes());
    }

    @GetMapping("/currencies")
    public ApiResponse<List<CurrencyResponse>> currencies() {
        return ApiResponse.ok("Currencies retrieved successfully", service.currencies());
    }

    @GetMapping("/system-settings")
    public ApiResponse<SystemSettingsResponse> systemSettings() {
        return ApiResponse.ok("System settings retrieved successfully", service.systemSettings());
    }
}