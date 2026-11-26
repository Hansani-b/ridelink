package com.ridelink.driver.dto;

import java.util.List;

import com.ridelink.driver.model.DriverProfile;

public class DriverResponse {
    private String id;
    private String userId;
    private String licenseNumber;
    private DriverProfile.Vehicle vehicle;
    private boolean available;
    private List<String> serviceAreas;
    private double currentLat;
    private double currentLng;
    private double rating;

    public static DriverResponse from(DriverProfile d) {
        DriverResponse r = new DriverResponse();
        r.id = d.getId();
        r.userId = d.getUserId();
        r.licenseNumber = d.getLicenseNumber();
        r.vehicle = d.getVehicle();
        r.available = d.isAvailable();
        r.serviceAreas = d.getServiceAreas();
        r.currentLat = d.getCurrentLat();
        r.currentLng = d.getCurrentLng();
        r.rating = d.getRating();
        return r;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getLicenseNumber() { return licenseNumber; }
    public DriverProfile.Vehicle getVehicle() { return vehicle; }
    public boolean isAvailable() { return available; }
    public List<String> getServiceAreas() { return serviceAreas; }
    public double getCurrentLat() { return currentLat; }
    public double getCurrentLng() { return currentLng; }
    public double getRating() { return rating; }
}