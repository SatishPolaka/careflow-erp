package com.careflow.product.web;

import com.careflow.product.common.ApiResponse;
import com.careflow.product.dto.response.*;
import com.careflow.product.service.LookupService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lookups")
public class LookupController {
    private final LookupService service;
    public LookupController(LookupService service) { this.service = service; }

    @GetMapping("/product-categories")
    public ApiResponse<List<ProductCategoryResponse>> categories() {
        return ApiResponse.ok("Product categories retrieved successfully", service.categories());
    }

    @GetMapping("/units-of-measure")
    public ApiResponse<List<UnitOfMeasureResponse>> uoms() {
        return ApiResponse.ok("Units of measure retrieved successfully", service.uoms());
    }

    @GetMapping("/currencies")
    public ApiResponse<List<CurrencyResponse>> currencies() {
        return ApiResponse.ok("Currencies retrieved successfully", service.currencies());
    }
}
