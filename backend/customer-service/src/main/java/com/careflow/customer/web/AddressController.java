package com.careflow.customer.web;

import com.careflow.customer.common.ApiResponse;
import com.careflow.customer.dto.request.AddressRequest;
import com.careflow.customer.dto.response.AddressResponse;
import com.careflow.customer.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/addresses")
public class AddressController {
    private final AddressService service;
    public AddressController(AddressService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> add(@PathVariable Long customerId, @Valid @RequestBody AddressRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Address added successfully", service.add(customerId, req)));
    }

    @GetMapping
    public ApiResponse<List<AddressResponse>> list(@PathVariable Long customerId,
                                                   @RequestParam(required = false) String addressType,
                                                   @RequestParam(defaultValue = "true") boolean activeOnly) {
        return ApiResponse.ok("Addresses retrieved successfully", service.list(customerId, addressType, activeOnly));
    }

    @PutMapping("/{addressId}")
    public ApiResponse<AddressResponse> update(@PathVariable Long customerId, @PathVariable Long addressId,
                                               @Valid @RequestBody AddressRequest req) {
        return ApiResponse.ok("Address updated successfully", service.update(customerId, addressId, req));
    }

    @PatchMapping("/{addressId}/default-billing")
    public ApiResponse<AddressResponse> setDefaultBilling(@PathVariable Long customerId, @PathVariable Long addressId) {
        return ApiResponse.ok("Default billing address set", service.setDefault(customerId, addressId, "BILLING"));
    }

    @PatchMapping("/{addressId}/default-shipping")
    public ApiResponse<AddressResponse> setDefaultShipping(@PathVariable Long customerId, @PathVariable Long addressId) {
        return ApiResponse.ok("Default shipping address set", service.setDefault(customerId, addressId, "SHIPPING"));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deactivate(@PathVariable Long customerId, @PathVariable Long addressId) {
        service.deactivate(customerId, addressId);
        return ResponseEntity.noContent().build();
    }
}