package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.Lead;

/**
 * Scoring rule based on lead engagement/state progression.
 * Leads that have progressed through states show higher engagement.
 * Weight: 15%
 * 
 * QUALIFIED = 1.0 (highest engagement)
 * CONTACTED = 0.7
 * NEW = 0.4
 * CONVERTED/LOST = 0.0 (terminal states not scored)
 */
public class EngagementRule implements ScoringRule {

    @Override
    public String getName() {
        return "engagement";
    }

    @Override
    public int getWeight() {
        return 15;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead.getState() == null) {
            return 0.0;
        }

        // Terminal states shouldn't really be scored, but return 0
        if (lead.getState().isTerminal()) {
            return 0.0;
        }

        return switch (lead.getState()) {
            case QUALIFIED -> 1.0;
            case CONTACTED -> 0.7;
            case NEW -> 0.4;
            default -> 0.0;
        };
    }
}

