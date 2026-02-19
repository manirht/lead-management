package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.Lead;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lead scoring engine - combines multiple scoring rules.
 * Pure domain logic - no Spring dependencies.
 */
public class LeadScoringEngine {

    private final List<ScoringRule> rules;

    public LeadScoringEngine(List<ScoringRule> rules) {
        this.rules = rules;
    }

    /**
     * Score a lead using all registered rules.
     * Calculates weighted average of all rule scores.
     *
     * @param lead the lead to score
     * @return scoring result with final score and breakdown
     */
    public ScoringResult score(Lead lead) {
        Map<String, Double> breakdown = new HashMap<>();
        double weightedSum = 0.0;
        int totalWeight = 0;

        for (ScoringRule rule : rules) {
            double ruleScore = rule.evaluate(lead);
            breakdown.put(rule.getName(), ruleScore);
            weightedSum += ruleScore * rule.getWeight();
            totalWeight += rule.getWeight();
        }

        // Calculate final score as percentage (0-100)
        int finalScore = totalWeight > 0 
                ? (int) Math.round(weightedSum / totalWeight * 100) 
                : 0;

        return ScoringResult.builder()
                .finalScore(finalScore)
                .breakdown(breakdown)
                .build();
    }
}

