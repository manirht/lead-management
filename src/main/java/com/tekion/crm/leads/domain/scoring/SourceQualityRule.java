package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.Lead;

/**
 * Scoring rule based on lead source quality.
 * Weight: 20%
 * 
 * REFERRAL = 1.0 (highest quality)
 * WEBSITE = 0.7
 * PHONE = 0.5
 * WALKIN = 0.3 (lowest quality)
 */
public class SourceQualityRule implements ScoringRule {

    @Override
    public String getName() {
        return "sourceQuality";
    }

    @Override
    public int getWeight() {
        return 20;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead.getSource() == null) {
            return 0.0;
        }
        return switch (lead.getSource()) {
            case REFERRAL -> 1.0;
            case WEBSITE -> 0.7;
            case PHONE -> 0.5;
            case WALKIN -> 0.3;
        };
    }
}

