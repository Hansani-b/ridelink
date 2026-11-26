package com.ridelink.ride.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ridelink.ride.model.Ride;

public interface RideRepository extends MongoRepository<Ride, String> {
    List<Ride> findByPassengerIdOrderByCreatedAtDesc(String passengerId);
    List<Ride> findByDriverUserIdOrderByCreatedAtDesc(String driverUserId);
    List<Ride> findByStatus(Ride.RideStatus status);
}