package com.tekion.crm.leads.domain.lead;

import lombok.Value;

/**
 * Phone number value object with normalization and E164 support.
 * Immutable - bad data can't exist.
 */
@Value
public class PhoneCoordinate {
    String countryCode;
    String number;

    public PhoneCoordinate(String countryCode, String number) {
        if (number == null || number.replaceAll("[^0-9]", "").length() < 10) {
            throw new IllegalArgumentException("Invalid phone number: " + number);
        }
        this.countryCode = countryCode != null ? countryCode : "+1";
        this.number = number.replaceAll("[^0-9]", ""); // Normalize: strip non-digits
    }

    /**
     * Returns the phone number in E.164 format.
     */
    public String toE164() {
        return countryCode + number;
    }
}

