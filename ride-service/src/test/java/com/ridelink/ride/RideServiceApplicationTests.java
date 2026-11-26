package com.ridelink.ride;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

import com.ridelink.ride.service.FareCalculator;

class FareCalculatorTest {

    FareCalculator calc = new FareCalculator(100.0, 50.0);

    @Test
    void samePoint_zeroDistance_baseFare() {
        assertThat(calc.distanceKm(6.9271, 79.8612, 6.9271, 79.8612)).isEqualTo(0.0);
        assertThat(calc.estimate(0)).isEqualTo(100.0);
    }

    @Test
    void knownDistance() {
        // Colombo to Kandy ~ 95-115 km straight line
        double km = calc.distanceKm(6.9271, 79.8612, 7.2906, 80.6337);
        assertThat(km).isBetween(80.0, 120.0);
    }
}