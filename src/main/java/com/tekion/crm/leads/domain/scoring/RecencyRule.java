package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.Lead;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Scoring rule based on lead recency (how recently the lead was created).
 * More recent leads are hotter and should be prioritized.
 * Weight: 15%
 * 
 * < 24 hours = 1.0 (hot lead)
 * < 7 days = 0.7
 * < 30 days = 0.4
 * > 30 days = 0.1 (cold lead)
 */
public class RecencyRule implements ScoringRule {

    @Override
    public String getName() {
        return "recency";
    }

    @Override
    public int getWeight() {
        return 15;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead.getCreatedAt() == null) {
            return 0.1;
        }

        long daysSinceCreated = ChronoUnit.DAYS.between(lead.getCreatedAt(), Instant.now());

        if (daysSinceCreated < 1) {
            return 1.0;
        } else if (daysSinceCreated < 7) {
            return 0.7;
        } else if (daysSinceCreated < 30) {
            return 0.4;
        }
        return 0.1;
    }
}

