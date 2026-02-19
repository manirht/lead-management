package com.tekion.crm.leads.infrastructure.config;

import com.tekion.crm.leads.domain.scoring.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Spring configuration for the scoring engine.
 * Registers all scoring rules and wires them into the engine.
 */
@Configuration
public class ScoringConfig {

    @Bean
    public ScoringRule sourceQualityRule() {
        return new SourceQualityRule();
    }

    @Bean
    public ScoringRule vehicleAgeRule() {
        return new VehicleAgeRule();
    }

    @Bean
    public ScoringRule tradeInValueRule() {
        return new TradeInValueRule();
    }

    @Bean
    public ScoringRule engagementRule() {
        return new EngagementRule();
    }

    @Bean
    public ScoringRule recencyRule() {
        return new RecencyRule();
    }

    /**
     * Create the scoring engine with all registered rules.
     * Spring auto-collects all ScoringRule beans.
     */
    @Bean
    public LeadScoringEngine leadScoringEngine(List<ScoringRule> rules) {
        return new LeadScoringEngine(rules);
    }
}

