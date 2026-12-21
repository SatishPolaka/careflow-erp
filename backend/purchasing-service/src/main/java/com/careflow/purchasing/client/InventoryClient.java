package com.careflow.purchasing.client;

import com.careflow.purchasing.client.dto.WarehouseClientDto;
import com.careflow.purchasing.common.exception.ResourceNotFoundException;
import com.careflow.purchasing.common.exception.ServiceUnavailableException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;

@Component
public class InventoryClient {
    private final RestClient restClient;
    private final ObjectMapper om = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public InventoryClient(@Value("${careflow.clients.inventory-service.url}") String baseUrl, @Value("${careflow.auth.service-token:careflow-internal-2026}") String serviceToken) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).defaultHeader("X-Service-Token", serviceToken).build();
    }

    public WarehouseClientDto getWarehouse(Long id) {
        try {
            String json = restClient.get().uri("/api/v1/warehouses/{id}", id).retrieve().body(String.class);
            JsonNode data = om.readTree(json).path("data");
            return om.treeToValue(data, WarehouseClientDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Warehouse not found: " + id);
        } catch (HttpClientErrorException e) {
            throw new ServiceUnavailableException("inventory-service error: " + e.getMessage());
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("inventory-service is unavailable");
        } catch (Exception e) {
            throw new ServiceUnavailableException("inventory-service call failed: " + e.getMessage());
        }
    }

    public boolean stockRowExists(Long productId, Long warehouseId) {
        try {
            restClient.get().uri("/api/v1/inventory/stock/{p}/{w}", productId, warehouseId)
                    .retrieve().body(String.class);
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (Exception e) {
            throw new ServiceUnavailableException("inventory-service is unavailable");
        }
    }

    public void addStock(Long productId, Long warehouseId, int qty, String remarks, Long createdBy) {
        Map<String, Object> body = new HashMap<>();
        body.put("productId", productId);
        body.put("warehouseId", warehouseId);
        body.put("delta", qty);
        body.put("remarks", remarks);
        if (createdBy != null) body.put("createdBy", createdBy);
        try {
            restClient.post().uri("/api/v1/inventory/adjustments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body).retrieve().body(String.class);
        } catch (HttpClientErrorException e) {
            throw new ServiceUnavailableException("inventory-service error: " + e.getResponseBodyAsString());
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("inventory-service is unavailable");
        }
    }

    public void createOpeningStock(Long productId, Long warehouseId, int qty, String remarks, Long createdBy) {
        Map<String, Object> body = new HashMap<>();
        body.put("productId", productId);
        body.put("warehouseId", warehouseId);
        body.put("quantity", qty);
        body.put("reorderLevel", 0);
        body.put("remarks", remarks);
        if (createdBy != null) body.put("createdBy", createdBy);
        try {
            restClient.post().uri("/api/v1/inventory/stock/opening")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body).retrieve().body(String.class);
        } catch (HttpClientErrorException e) {
            throw new ServiceUnavailableException("inventory-service error: " + e.getResponseBodyAsString());
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("inventory-service is unavailable");
        }
    }
}