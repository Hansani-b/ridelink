package com.ridelink.ride.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ridelink.ride.client.DriverClient;
import com.ridelink.ride.client.PaymentClient;
import com.ridelink.ride.dto.FareEstimateRequest;
import com.ridelink.ride.dto.FareEstimateResponse;
import com.ridelink.ride.dto.RideRequest;
import com.ridelink.ride.dto.RideResponse;
import com.ridelink.ride.model.Ride;
import com.ridelink.ride.repository.RideRepository;

@Service
public class RideService {

    private final RideRepository repo;
    private final FareCalculator fareCalc;
    private final DriverClient driverClient;
    private final PaymentClient paymentClient;

    public RideService(RideRepository repo, FareCalculator fareCalc,
                       DriverClient driverClient, PaymentClient paymentClient) {
        this.repo = repo;
        this.fareCalc = fareCalc;
        this.driverClient = driverClient;
        this.paymentClient = paymentClient;
    }

    public FareEstimateResponse estimate(FareEstimateRequest req) {
        double km = fareCalc.distanceKm(req.getPickupLat(), req.getPickupLng(),
                                         req.getDestLat(), req.getDestLng());
        km = Math.round(km * 100.0) / 100.0;
        return new FareEstimateResponse(km, fareCalc.estimate(km));
    }

    public RideResponse requestRide(String passengerId, RideRequest req) {
        double km = fareCalc.distanceKm(req.getPickupLat(), req.getPickupLng(),
                                         req.getDestLat(), req.getDestLng());
        km = Math.round(km * 100.0) / 100.0;
        double fare = fareCalc.estimate(km);

        Ride ride = new Ride();
        ride.setPassengerId(passengerId);
        ride.setPickupLocation(req.getPickupLocation());
        ride.setPickupLat(req.getPickupLat());
        ride.setPickupLng(req.getPickupLng());
        ride.setDestinationLocation(req.getDestinationLocation());
        ride.setDestLat(req.getDestLat());
        ride.setDestLng(req.getDestLng());
        ride.setDistanceKm(km);
        ride.setEstimatedFare(fare);
        ride.setStatus(Ride.RideStatus.REQUESTED);
        repo.save(ride);

        // Interservice call 1: get available drivers
        try {
            List<Map<String, Object>> drivers = driverClient.getAvailableDrivers(req.getServiceArea());
            if (drivers == null || drivers.isEmpty()) {
                // Negative scenario: no driver
                ride.setStatus(Ride.RideStatus.CANCELLED);
                ride.setCancellationReason("NO_AVAILABLE_DRIVER");
                ride.setCancelledAt(Instant.now());
                repo.save(ride);
                throw new IllegalStateException("No available drivers at the moment");
            }

            // Pick closest driver (documented simple strategy)
            Map<String, Object> closest = drivers.stream()
                .min(Comparator.comparingDouble(d -> distanceTo(ride, d)))
                .orElseThrow();
            ride.setDriverId((String) closest.get("id"));
            ride.setDriverUserId((String) closest.get("userId"));
            ride.setStatus(Ride.RideStatus.ASSIGNED);
            repo.save(ride);

            // Mark driver unavailable
            try {
                driverClient.setAvailability(ride.getDriverUserId(), false);
            } catch (Exception ignored) { /* non-fatal */ }

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            // Fallback: keep REQUESTED and log
        }

        return RideResponse.from(ride);
    }

    private double distanceTo(Ride r, Map<String, Object> d) {
        double lat = ((Number) d.getOrDefault("currentLat", 0)).doubleValue();
        double lng = ((Number) d.getOrDefault("currentLng", 0)).doubleValue();
        return fareCalc.distanceKm(r.getPickupLat(), r.getPickupLng(), lat, lng);
    }

    public RideResponse acceptRide(String rideId, String driverUserId) {
        Ride ride = find(rideId);
        ensureTransition(ride, Ride.RideStatus.ASSIGNED, Ride.RideStatus.ACCEPTED);
        if (!driverUserId.equals(ride.getDriverUserId())) {
            throw new SecurityException("Not your assigned ride");
        }
        ride.setStatus(Ride.RideStatus.ACCEPTED);
        ride.setAcceptedAt(Instant.now());
        repo.save(ride);
        return RideResponse.from(ride);
    }

    public RideResponse startRide(String rideId, String driverUserId) {
        Ride ride = find(rideId);
        ensureTransition(ride, Ride.RideStatus.ACCEPTED, Ride.RideStatus.IN_PROGRESS);
        if (!driverUserId.equals(ride.getDriverUserId())) {
            throw new SecurityException("Not your assigned ride");
        }
        ride.setStatus(Ride.RideStatus.IN_PROGRESS);
        ride.setStartedAt(Instant.now());
        repo.save(ride);
        return RideResponse.from(ride);
    }

    public RideResponse completeRide(String rideId, String driverUserId) {
        Ride ride = find(rideId);
        ensureTransition(ride, Ride.RideStatus.IN_PROGRESS, Ride.RideStatus.COMPLETED);
        if (!driverUserId.equals(ride.getDriverUserId())) {
            throw new SecurityException("Not your assigned ride");
        }
        ride.setStatus(Ride.RideStatus.COMPLETED);
        ride.setCompletedAt(Instant.now());
        ride.setFinalFare(ride.getEstimatedFare());
        repo.save(ride);

        // Interservice call 2: simulated payment
        try {
            Map<String, Object> payment = paymentClient.pay(
                    ride.getId(), ride.getPassengerId(), ride.getFinalFare());
            if (payment != null && Boolean.FALSE.equals(payment.get("success"))) {
                throw new IllegalStateException("Payment failed: " + payment.get("message"));
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Payment service unavailable: " + e.getMessage());
        }

        // Free the driver
        try { driverClient.setAvailability(ride.getDriverUserId(), true); }
        catch (Exception ignored) {}

        return RideResponse.from(ride);
    }

    public RideResponse cancelRide(String rideId, String userId, String reason) {
        Ride ride = find(rideId);
        if (!userId.equals(ride.getPassengerId()) && !userId.equals(ride.getDriverUserId())) {
            throw new SecurityException("Not allowed to cancel");
        }
        if (ride.getStatus() == Ride.RideStatus.COMPLETED
                || ride.getStatus() == Ride.RideStatus.CANCELLED) {
            throw new IllegalStateException("Cannot cancel ride in " + ride.getStatus());
        }
        ride.setStatus(Ride.RideStatus.CANCELLED);
        ride.setCancellationReason(reason == null ? "USER_CANCELLED" : reason);
        ride.setCancelledAt(Instant.now());
        repo.save(ride);
        if (ride.getDriverUserId() != null) {
            try { driverClient.setAvailability(ride.getDriverUserId(), true); }
            catch (Exception ignored) {}
        }
        return RideResponse.from(ride);
    }

    public RideResponse get(String rideId, String userId, String role) {
        Ride ride = find(rideId);
        boolean isOwner = userId.equals(ride.getPassengerId()) || userId.equals(ride.getDriverUserId());
        if (!isOwner && !"ADMIN".equals(role)) throw new SecurityException("Not allowed");
        return RideResponse.from(ride);
    }

    public List<RideResponse> myRides(String userId, String role) {
        List<Ride> list = "DRIVER".equals(role)
                ? repo.findByDriverUserIdOrderByCreatedAtDesc(userId)
                : repo.findByPassengerIdOrderByCreatedAtDesc(userId);
        return list.stream().map(RideResponse::from).toList();
    }

    private Ride find(String id) {
        return repo.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Ride not found: " + id));
    }

    private void ensureTransition(Ride ride, Ride.RideStatus from, Ride.RideStatus to) {
        if (ride.getStatus() != from) {
            throw new IllegalStateException(
                "Invalid transition: cannot go " + ride.getStatus() + " -> " + to);
        }
    }
}