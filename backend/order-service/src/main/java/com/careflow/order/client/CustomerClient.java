package com.careflow.order.client;

import com.careflow.order.client.dto.CustomerClientDto;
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
public class CustomerClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper()
        .configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public CustomerClient(@Value("${careflow.clients.customer-service.url}") String baseUrl, @Value("${careflow.auth.service-token:careflow-internal-2026}") String serviceToken) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).defaultHeader("X-Service-Token", serviceToken).build();
    }

    public CustomerClientDto getCustomer(Long id) {
        try {
            String json = restClient.get()
                    .uri("/api/v1/customers/{id}", id)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(json);
            JsonNode data = root.path("data");
            return objectMapper.treeToValue(data, CustomerClientDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Customer not found: " + id);
        } catch (HttpClientErrorException e) {
            throw new ServiceUnavailableException("customer-service error for customer " + id + ": " + e.getMessage());
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("customer-service is unavailable");
        } catch (Exception e) {
            throw new ServiceUnavailableException("customer-service call failed: " + e.getMessage());
        }
    }
}