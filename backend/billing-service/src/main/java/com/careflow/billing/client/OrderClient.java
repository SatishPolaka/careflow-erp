package com.careflow.billing.client;

import com.careflow.billing.client.dto.OrderClientDto;
import com.careflow.billing.common.exception.ResourceNotFoundException;
import com.careflow.billing.common.exception.ServiceUnavailableException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OrderClient {
    private final RestClient restClient;
    private final ObjectMapper om = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
        .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public OrderClient(@Value("${careflow.clients.order-service.url}") String baseUrl, @Value("${careflow.auth.service-token:careflow-internal-2026}") String serviceToken) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).defaultHeader("X-Service-Token", serviceToken).build();
    }

    public OrderClientDto getOrder(Long id) {
        try {
            String json = restClient.get().uri("/api/v1/orders/{id}", id).retrieve().body(String.class);
            JsonNode data = om.readTree(json).path("data");
            return om.treeToValue(data, OrderClientDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Order not found: " + id);
        } catch (HttpClientErrorException e) {
            throw new ServiceUnavailableException("order-service error: " + e.getMessage());
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("order-service is unavailable");
        } catch (Exception e) {
            throw new ServiceUnavailableException("order-service call failed: " + e.getMessage());
        }
    }
}