package com.ridelink.ride.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FareCalculator {

    private final double baseFare;
    private final double perKm;

    public FareCalculator(@Value("${pricing.base-fare}") double baseFare,
                          @Value("${pricing.per-km}") double perKm) {
        this.baseFare = baseFare;
        this.perKm = perKm;
    }

    /** Haversine distance in km */
    public double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLng/2) * Math.sin(dLng/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    public double estimate(double distanceKm) {
        return Math.round((baseFare + (perKm * distanceKm)) * 100.0) / 100.0;
    }
}