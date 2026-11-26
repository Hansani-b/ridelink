package com.ridelink.ride.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    private final RestClient client;

    public PaymentClient(@Value("${services.payment-url}") String url) {
        this.client = RestClient.builder().baseUrl(url).build();
    }

    public Map<String, Object> pay(String rideId, String passengerId, double amount) {
        return client.post().uri("/api/payments")
                .body(Map.of("rideId", rideId,
                             "passengerId", passengerId,
                             "amount", amount))
                .retrieve()
                .body(Map.class);
    }
}