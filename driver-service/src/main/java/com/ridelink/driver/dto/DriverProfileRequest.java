package com.ridelink.driver.dto;

import com.ridelink.driver.model.DriverProfile;

import java.util.List;

public class DriverProfileRequest {
    private String licenseNumber;
    private DriverProfile.Vehicle vehicle;
    private List<String> serviceAreas;
    private Double currentLat;
    private Double currentLng;

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public DriverProfile.Vehicle getVehicle() { return vehicle; }
    public void setVehicle(DriverProfile.Vehicle vehicle) { this.vehicle = vehicle; }
    public List<String> getServiceAreas() { return serviceAreas; }
    public void setServiceAreas(List<String> serviceAreas) { this.serviceAreas = serviceAreas; }
    public Double getCurrentLat() { return currentLat; }
    public void setCurrentLat(Double currentLat) { this.currentLat = currentLat; }
    public Double getCurrentLng() { return currentLng; }
    public void setCurrentLng(Double currentLng) { this.currentLng = currentLng; }
}