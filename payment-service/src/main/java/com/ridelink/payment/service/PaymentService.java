package com.ridelink.payment.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ridelink.payment.dto.PaymentRequest;
import com.ridelink.payment.dto.PaymentResponse;
import com.ridelink.payment.model.Payment;
import com.ridelink.payment.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository repo;

    public PaymentService(PaymentRepository repo) { this.repo = repo; }

    public PaymentResponse process(PaymentRequest req) {
        if (req.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Payment p = new Payment();
        p.setRideId(req.getRideId());
        p.setPassengerId(req.getPassengerId());
        p.setAmount(req.getAmount());
        p.setMethod(req.getMethod() == null ? "CARD" : req.getMethod());

        // Simulated payment: decline if amount > 10000 or simulateFailure flag
        if (req.isSimulateFailure() || req.getAmount() > 10000) {
            p.setStatus(Payment.PaymentStatus.FAILED);
            p.setFailureReason(req.isSimulateFailure()
                    ? "Simulated failure"
                    : "Amount exceeds simulated limit");
        } else {
            p.setStatus(Payment.PaymentStatus.SUCCESS);
            p.setPaidAt(Instant.now());
        }
        repo.save(p);
        return PaymentResponse.from(p);
    }

    public List<PaymentResponse> getByRide(String rideId) {
        return repo.findByRideId(rideId).stream().map(PaymentResponse::from).toList();
    }

    public List<PaymentResponse> getByPassenger(String passengerId) {
        return repo.findByPassengerIdOrderByCreatedAtDesc(passengerId)
                .stream().map(PaymentResponse::from).toList();
    }

    public PaymentResponse getById(String id) {
        return PaymentResponse.from(repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found")));
    }
}