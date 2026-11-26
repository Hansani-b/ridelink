package com.ridelink.driver.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ridelink.driver.model.DriverProfile;

public interface DriverProfileRepository extends MongoRepository<DriverProfile, String> {
    Optional<DriverProfile> findByUserId(String userId);
    List<DriverProfile> findByAvailableTrueAndServiceAreasContaining(String area);
    List<DriverProfile> findByAvailableTrue();
}