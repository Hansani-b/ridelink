package com.ridelink.driver.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ridelink.driver.dto.AvailabilityRequest;
import com.ridelink.driver.dto.DriverProfileRequest;
import com.ridelink.driver.dto.DriverResponse;
import com.ridelink.driver.dto.LocationRequest;
import com.ridelink.driver.service.DriverService;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService service;

    public DriverController(DriverService service) {
        this.service = service;
    }

    @PostMapping("/profile")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverResponse> createOrUpdate(Authentication auth,
                                                         @RequestBody DriverProfileRequest req) {
        return ResponseEntity.ok(service.createOrUpdateProfile(auth.getName(), req));
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverResponse> getMyProfile(Authentication auth) {
        return ResponseEntity.ok(service.getByUserId(auth.getName()));
    }

    @PutMapping("/availability")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverResponse> setAvailability(Authentication auth,
                                                           @RequestBody AvailabilityRequest req) {
        return ResponseEntity.ok(service.setAvailability(auth.getName(), req.isAvailable()));
    }

    @PutMapping("/location")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<DriverResponse> updateLocation(Authentication auth,
                                                          @RequestBody LocationRequest req) {
        return ResponseEntity.ok(service.updateLocation(auth.getName(), req.getLat(), req.getLng()));
    }

    // Used by Ride Service internally
    @GetMapping("/available")
    public ResponseEntity<List<DriverResponse>> available(@RequestParam(required = false) String area) {
        return ResponseEntity.ok(service.getAvailableDrivers(area));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(service.getById(id));
    }
}