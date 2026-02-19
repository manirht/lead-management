package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.Lead;

import java.math.BigDecimal;

/**
 * Scoring rule based on trade-in value.
 * Higher trade-in value indicates higher purchase intent and budget.
 * Weight: 25%
 * 
 * > $10k = 1.0
 * > $5k = 0.7
 * > $0 = 0.4
 * none = 0.1
 */
public class TradeInValueRule implements ScoringRule {

    private static final BigDecimal TEN_THOUSAND = new BigDecimal("10000");
    private static final BigDecimal FIVE_THOUSAND = new BigDecimal("5000");

    @Override
    public String getName() {
        return "tradeInValue";
    }

    @Override
    public int getWeight() {
        return 25;
    }

    @Override
    public double evaluate(Lead lead) {
        if (lead.getVehicleInterest() == null || !lead.getVehicleInterest().hasTradeIn()) {
            return 0.1;
        }

        BigDecimal tradeInValue = lead.getVehicleInterest().getTradeInValue();

        if (tradeInValue.compareTo(TEN_THOUSAND) > 0) {
            return 1.0;
        } else if (tradeInValue.compareTo(FIVE_THOUSAND) > 0) {
            return 0.7;
        } else if (tradeInValue.compareTo(BigDecimal.ZERO) > 0) {
            return 0.4;
        }
        return 0.1;
    }
}

