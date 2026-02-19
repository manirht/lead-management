package com.tekion.crm.leads.domain.lead;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PhoneCoordinate value object.
 */
class PhoneCoordinateTest {

    @Test
    void shouldCreatePhoneWithCountryCode() {
        PhoneCoordinate phone = new PhoneCoordinate("+91", "9876543210");
        
        assertEquals("+91", phone.getCountryCode());
        assertEquals("9876543210", phone.getNumber());
    }

    @Test
    void shouldDefaultToUSCountryCode() {
        PhoneCoordinate phone = new PhoneCoordinate(null, "5551234567");
        
        assertEquals("+1", phone.getCountryCode());
    }

    @Test
    void shouldNormalizePhoneNumber() {
        PhoneCoordinate phone = new PhoneCoordinate("+1", "(555) 123-4567");
        
        assertEquals("5551234567", phone.getNumber());
    }

    @Test
    void shouldFormatToE164() {
        PhoneCoordinate phone = new PhoneCoordinate("+44", "7911123456");
        
        assertEquals("+447911123456", phone.toE164());
    }

    @Test
    void shouldThrowForShortPhoneNumber() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneCoordinate("+1", "12345")
        );
        
        assertTrue(exception.getMessage().contains("Invalid phone"));
    }

    @Test
    void shouldThrowForNullPhoneNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PhoneCoordinate("+1", null)
        );
    }
}

