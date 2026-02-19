package com.tekion.crm.leads.domain.lead;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VehicleInterest value object.
 */
class VehicleInterestTest {

    @Test
    void shouldCreateVehicleInterest() {
        VehicleInterest interest = new VehicleInterest("Toyota", "Camry", 2020, new BigDecimal("15000"));
        
        assertEquals("Toyota", interest.getMake());
        assertEquals("Camry", interest.getModel());
        assertEquals(2020, interest.getYear());
        assertEquals(new BigDecimal("15000"), interest.getTradeInValue());
    }

    @Test
    void shouldCalculateVehicleAge() {
        VehicleInterest interest = new VehicleInterest("Honda", "Accord", 2020, null);
        
        int age = interest.getCurrentVehicleAge(Year.of(2025));
        
        assertEquals(5, age);
    }

    @Test
    void shouldReturnZeroAgeForCurrentYear() {
        VehicleInterest interest = new VehicleInterest("Ford", "F-150", 2025, null);
        
        int age = interest.getCurrentVehicleAge(Year.of(2025));
        
        assertEquals(0, age);
    }

    @Test
    void shouldIdentifyTradeIn() {
        VehicleInterest withTradeIn = new VehicleInterest("BMW", "X5", 2019, new BigDecimal("25000"));
        VehicleInterest withoutTradeIn = new VehicleInterest("BMW", "X5", 2019, null);
        VehicleInterest withZeroTradeIn = new VehicleInterest("BMW", "X5", 2019, BigDecimal.ZERO);
        
        assertTrue(withTradeIn.hasTradeIn());
        assertFalse(withoutTradeIn.hasTradeIn());
        assertFalse(withZeroTradeIn.hasTradeIn());
    }

    @Test
    void shouldThrowForNullMake() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VehicleInterest(null, "Camry", 2020, null)
        );
    }

    @Test
    void shouldThrowForInvalidYear() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VehicleInterest("Toyota", "Camry", 1800, null)
        );
    }
}

