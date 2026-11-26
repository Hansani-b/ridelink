package com.ridelink.driver.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ridelink.driver.dto.DriverProfileRequest;
import com.ridelink.driver.dto.DriverResponse;
import com.ridelink.driver.model.DriverProfile;
import com.ridelink.driver.repository.DriverProfileRepository;

@Service
public class DriverService {

    private final DriverProfileRepository repo;

    public DriverService(DriverProfileRepository repo) {
        this.repo = repo;
    }

    public DriverResponse createOrUpdateProfile(String userId, DriverProfileRequest req) {
        DriverProfile profile = repo.findByUserId(userId).orElseGet(() -> {
            DriverProfile p = new DriverProfile();
            p.setUserId(userId);
            return p;
        });

        profile.setLicenseNumber(req.getLicenseNumber());
        profile.setVehicle(req.getVehicle());
        profile.setServiceAreas(req.getServiceAreas());
        if (req.getCurrentLat() != null) profile.setCurrentLat(req.getCurrentLat());
        if (req.getCurrentLng() != null) profile.setCurrentLng(req.getCurrentLng());
        profile.setUpdatedAt(Instant.now());

        repo.save(profile);
        return DriverResponse.from(profile);
    }

    public DriverResponse getByUserId(String userId) {
        return DriverResponse.from(repo.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Driver profile not found")));
    }

    public DriverResponse setAvailability(String userId, boolean available) {
        DriverProfile p = repo.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Driver profile not found"));
        p.setAvailable(available);
        p.setUpdatedAt(Instant.now());
        repo.save(p);
        return DriverResponse.from(p);
    }

    public DriverResponse updateLocation(String userId, double lat, double lng) {
        DriverProfile p = repo.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Driver profile not found"));
        p.setCurrentLat(lat);
        p.setCurrentLng(lng);
        p.setUpdatedAt(Instant.now());
        repo.save(p);
        return DriverResponse.from(p);
    }

    public List<DriverResponse> getAvailableDrivers(String area) {
        List<DriverProfile> list = (area == null || area.isBlank())
                ? repo.findByAvailableTrue()
                : repo.findByAvailableTrueAndServiceAreasContaining(area);
        return list.stream().map(DriverResponse::from).toList();
    }

    public DriverResponse getById(String id) {
        return DriverResponse.from(repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found")));
    }
}