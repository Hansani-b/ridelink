package com.ridelink.ride.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class DriverClient {

    private final RestClient client;

    public DriverClient(@Value("${services.driver-url}") String url) {
        this.client = RestClient.builder().baseUrl(url).build();
    }

    public List<Map<String, Object>> getAvailableDrivers(String area) {
        String uri = "/api/drivers/available";
        if (area != null && !area.isBlank()) uri += "?area=" + area;
        return client.get().uri(uri)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public Map<String, Object> getDriver(String id) {
        return client.get().uri("/api/drivers/{id}", id)
                .retrieve()
                .body(Map.class);
    }

    public void setAvailability(String driverUserId, boolean available) {
        client.put().uri("/api/drivers/availability")
                .header("Authorization", AuthContext.getToken())
                .body(Map.of("available", available))
                .retrieve().toBodilessEntity();
    }
}