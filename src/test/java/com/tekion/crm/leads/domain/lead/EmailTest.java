package com.tekion.crm.leads.domain.lead;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Email value object.
 */
class EmailTest {

    @Test
    void shouldCreateValidEmail() {
        Email email = new Email("Test@Example.COM");
        
        assertEquals("test@example.com", email.getValue());
    }

    @Test
    void shouldNormalizeToLowercase() {
        Email email = new Email("JOHN.DOE@TEKION.COM");
        
        assertEquals("john.doe@tekion.com", email.getValue());
    }

    @Test
    void shouldThrowForNullEmail() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email(null)
        );
        
        assertTrue(exception.getMessage().contains("Invalid email"));
    }

    @Test
    void shouldThrowForEmailWithoutAtSymbol() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email("notanemail")
        );
        
        assertTrue(exception.getMessage().contains("Invalid email"));
    }

    @Test
    void shouldAcceptEmailWithMinimalValidation() {
        // Only checks for @ symbol
        Email email = new Email("a@b");
        
        assertEquals("a@b", email.getValue());
    }
}

