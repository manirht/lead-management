package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.Lead;

import java.time.Year;

/**
 * Scoring rule based on current vehicle age.
 * Older vehicles indicate higher purchase intent.
 * Weight: 25%
 * 
 * 5+ years = 1.0 (likely to buy)
 * 3-5 years = 0.6
 * < 3 years = 0.2 (less likely to buy new)
 */
public class VehicleAgeRule implements ScoringRule {

    @Override
    public String getName() {
        return "vehicleAge";
    }

    @Override
    public int getWeight() {
        return 25;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead.getVehicleInterest() == null) {
            return 0.0;
        }

        int vehicleAge = lead.getVehicleInterest().getCurrentVehicleAge(Year.now());

        if (vehicleAge >= 5) {
            return 1.0;
        } else if (vehicleAge >= 3) {
            return 0.6;
        } else {
            return 0.2;
        }
    }
}

