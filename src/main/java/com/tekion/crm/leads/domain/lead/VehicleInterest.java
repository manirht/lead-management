package com.tekion.crm.leads.domain.lead;

import java.math.BigDecimal;
import java.time.Year;

/**
 * Vehicle interest value object - represents the vehicle a lead is interested in.
 * Immutable value object with behavior for age calculation.
 */
public class VehicleInterest {
    private final String make;
    private final String model;
    private final int year;
    private final BigDecimal tradeInValue; // Can be null if no trade-in

    public VehicleInterest(String make, String model, int year, BigDecimal tradeInValue) {
        if (make == null || make.isBlank()) {
            throw new IllegalArgumentException("Vehicle make is required");
        }
        if (year < 1900 || year > Year.now().getValue() + 2) {
            throw new IllegalArgumentException("Invalid vehicle year: " + year);
        }
        this.make = make;
        this.model = model;
        this.year = year;
        this.tradeInValue = tradeInValue;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public BigDecimal getTradeInValue() {
        return tradeInValue;
    }

    /**
     * Calculate the current age of the vehicle.
     *
     * @param currentYear the current year for calculation
     * @return age of the vehicle in years
     */
    public int getCurrentVehicleAge(Year currentYear) {
        return currentYear.getValue() - year;
    }

    /**
     * Calculate the current age of the vehicle using current system year.
     *
     * @return age of the vehicle in years
     */
    public int getCurrentVehicleAge() {
        return getCurrentVehicleAge(Year.now());
    }

    /**
     * Check if the lead has a trade-in vehicle.
     *
     * @return true if trade-in value is present and greater than zero
     */
    public boolean hasTradeIn() {
        return tradeInValue != null && tradeInValue.compareTo(BigDecimal.ZERO) > 0;
    }
}

