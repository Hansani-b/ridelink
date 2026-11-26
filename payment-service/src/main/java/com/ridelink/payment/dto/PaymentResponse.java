package com.ridelink.payment.dto;

import java.time.Instant;

import com.ridelink.payment.model.Payment;

public class PaymentResponse {
    private String id;
    private String rideId;
    private String passengerId;
    private double amount;
    private String method;
    private String status;
    private String failureReason;
    private Instant paidAt;
    private boolean success;

    public static PaymentResponse from(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.id = p.getId();
        r.rideId = p.getRideId();
        r.passengerId = p.getPassengerId();
        r.amount = p.getAmount();
        r.method = p.getMethod();
        r.status = p.getStatus().name();
        r.failureReason = p.getFailureReason();
        r.paidAt = p.getPaidAt();
        r.success = p.getStatus() == Payment.PaymentStatus.SUCCESS;
        return r;
    }

    public String getId() { return id; }
    public String getRideId() { return rideId; }
    public String getPassengerId() { return passengerId; }
    public double getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getStatus() { return status; }
    public String getFailureReason() { return failureReason; }
    public Instant getPaidAt() { return paidAt; }
    public boolean isSuccess() { return success; }
}