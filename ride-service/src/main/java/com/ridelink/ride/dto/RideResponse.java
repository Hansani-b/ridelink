package com.ridelink.ride.dto;

import java.time.Instant;

import com.ridelink.ride.model.Ride;

public class RideResponse {
    private String id;
    private String passengerId;
    private String driverId;
    private String driverUserId;
    private String pickupLocation;
    private String destinationLocation;
    private double distanceKm;
    private double estimatedFare;
    private double finalFare;
    private String status;
    private Instant createdAt;
    private Instant acceptedAt;
    private Instant startedAt;
    private Instant completedAt;
    private Instant cancelledAt;

    public static RideResponse from(Ride r) {
        RideResponse x = new RideResponse();
        x.id = r.getId();
        x.passengerId = r.getPassengerId();
        x.driverId = r.getDriverId();
        x.driverUserId = r.getDriverUserId();
        x.pickupLocation = r.getPickupLocation();
        x.destinationLocation = r.getDestinationLocation();
        x.distanceKm = r.getDistanceKm();
        x.estimatedFare = r.getEstimatedFare();
        x.finalFare = r.getFinalFare();
        x.status = r.getStatus().name();
        x.createdAt = r.getCreatedAt();
        x.acceptedAt = r.getAcceptedAt();
        x.startedAt = r.getStartedAt();
        x.completedAt = r.getCompletedAt();
        x.cancelledAt = r.getCancelledAt();
        return x;
    }

    public String getId() { return id; }
    public String getPassengerId() { return passengerId; }
    public String getDriverId() { return driverId; }
    public String getDriverUserId() { return driverUserId; }
    public String getPickupLocation() { return pickupLocation; }
    public String getDestinationLocation() { return destinationLocation; }
    public double getDistanceKm() { return distanceKm; }
    public double getEstimatedFare() { return estimatedFare; }
    public double getFinalFare() { return finalFare; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getAcceptedAt() { return acceptedAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public Instant getCancelledAt() { return cancelledAt; }
}