package com.careflow.contract.dto.response;

import java.math.BigDecimal;

public record ContractItemResponse(
    Long id, Long productId, String productCode, String productName,
    BigDecimal unitPrice, Integer maxQuantity
) {}