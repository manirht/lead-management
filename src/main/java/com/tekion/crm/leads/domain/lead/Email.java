package com.tekion.crm.leads.domain.lead;

import lombok.Value;

/**
 * Email value object with validation.
 * Immutable - bad data can't exist.
 */
@Value
public class Email {
    String value;

    public Email(String value) {
        if (value == null || !value.contains("@")) {
            throw new IllegalArgumentException("Invalid email: " + value);
        }
        this.value = value.toLowerCase();
    }
}

