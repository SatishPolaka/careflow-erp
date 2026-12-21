package com.careflow.order.client;

import com.careflow.order.client.dto.ProductClientDto;
import com.careflow.order.common.exception.ResourceNotFoundException;
import com.careflow.order.common.exception.ServiceUnavailableException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ProductClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper()
        .configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ProductClient(@Value("${careflow.clients.product-service.url}") String baseUrl, @Value("${careflow.auth.service-token:careflow-internal-2026}") String serviceToken) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).defaultHeader("X-Service-Token", serviceToken).build();
    }

    public ProductClientDto getProduct(Long id) {
        try {
            String json = restClient.get()
                    .uri("/api/v1/products/{id}", id)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(json);
            JsonNode data = root.path("data");
            return objectMapper.treeToValue(data, ProductClientDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Product not found: " + id);
        } catch (HttpClientErrorException e) {
            throw new ServiceUnavailableException("product-service error for product " + id + ": " + e.getMessage());
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("product-service is unavailable");
        } catch (Exception e) {
            throw new ServiceUnavailableException("product-service call failed: " + e.getMessage());
        }
    }
}