package com.careflow.contract.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductClientDto(
    Long id, String productCode, String productName, String productStatus
) {}