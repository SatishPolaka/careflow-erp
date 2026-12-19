package com.careflow.customer.web;

import com.careflow.customer.common.ApiResponse;
import com.careflow.customer.dto.request.ContactRequest;
import com.careflow.customer.dto.response.ContactResponse;
import com.careflow.customer.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/contacts")
public class ContactController {
    private final ContactService service;
    public ContactController(ContactService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<ContactResponse>> add(@PathVariable Long customerId, @Valid @RequestBody ContactRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Contact added successfully", service.add(customerId, req)));
    }

    @GetMapping
    public ApiResponse<List<ContactResponse>> list(@PathVariable Long customerId,
                                                   @RequestParam(defaultValue = "true") boolean activeOnly) {
        return ApiResponse.ok("Contacts retrieved successfully", service.list(customerId, activeOnly));
    }

    @PutMapping("/{contactId}")
    public ApiResponse<ContactResponse> update(@PathVariable Long customerId, @PathVariable Long contactId,
                                               @Valid @RequestBody ContactRequest req) {
        return ApiResponse.ok("Contact updated successfully", service.update(customerId, contactId, req));
    }

    @PatchMapping("/{contactId}/primary")
    public ApiResponse<ContactResponse> setPrimary(@PathVariable Long customerId, @PathVariable Long contactId) {
        return ApiResponse.ok("Primary contact updated successfully", service.setPrimary(customerId, contactId));
    }

    @DeleteMapping("/{contactId}")
    public ResponseEntity<Void> deactivate(@PathVariable Long customerId, @PathVariable Long contactId) {
        service.deactivate(customerId, contactId);
        return ResponseEntity.noContent().build();
    }
}