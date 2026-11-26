package com.ridelink.ride.dto;

public class FareEstimateResponse {
    private double distanceKm;
    private double estimatedFare;

    public FareEstimateResponse(double distanceKm, double estimatedFare) {
        this.distanceKm = distanceKm;
        this.estimatedFare = estimatedFare;
    }

    public double getDistanceKm() { return distanceKm; }
    public double getEstimatedFare() { return estimatedFare; }
}