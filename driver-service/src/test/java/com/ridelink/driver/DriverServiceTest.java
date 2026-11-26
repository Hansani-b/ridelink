package com.ridelink.driver;

import com.ridelink.driver.model.DriverProfile;
import com.ridelink.driver.repository.DriverProfileRepository;
import com.ridelink.driver.service.DriverService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
class DriverServiceTest {

    @Autowired DriverService service;
    @MockBean DriverProfileRepository repo;

    @Test
    void getAvailableDrivers_filtersByArea() {
        DriverProfile d = new DriverProfile();
        d.setId("1"); d.setUserId("u1"); d.setAvailable(true);
        d.setServiceAreas(List.of("Colombo"));
        when(repo.findByAvailableTrueAndServiceAreasContaining("Colombo"))
            .thenReturn(List.of(d));

        var result = service.getAvailableDrivers("Colombo");
        assertThat(result).hasSize(1);
    }

    @Test
    void availability_whenNotFound_throws() {
        when(repo.findByUserId("x")).thenReturn(Optional.empty());
        org.junit.jupiter.api.Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> service.setAvailability("x", true));
    }
}