package com.ridelink.payment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ridelink.payment.dto.PaymentRequest;
import com.ridelink.payment.dto.PaymentResponse;
import com.ridelink.payment.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) { this.service = service; }

    // Called by Ride Service internally (no explicit auth needed for internal demo)
    @PostMapping
    public ResponseEntity<PaymentResponse> pay(@RequestBody PaymentRequest req) {
        PaymentResponse res = service.process(req);
        return ResponseEntity.status(res.isSuccess() ? HttpStatus.CREATED : HttpStatus.PAYMENT_REQUIRED)
                .body(res);
    }

    @GetMapping("/ride/{rideId}")
    public ResponseEntity<List<PaymentResponse>> byRide(@PathVariable String rideId) {
        return ResponseEntity.ok(service.getByRide(rideId));
    }

    @GetMapping("/my")
    public ResponseEntity<List<PaymentResponse>> my(Authentication auth) {
        return ResponseEntity.ok(service.getByPassenger(auth.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> get(@PathVariable String id) {
        return ResponseEntity.ok(service.getById(id));
    }
}