package com.tekion.crm.leads.domain.scoring;

import lombok.Builder;
import lombok.Value;

import java.util.Map;

/**
 * Scoring result value object.
 * Contains the final score and breakdown by rule.
 */
@Value
@Builder
public class ScoringResult {
    /**
     * Final composite score (0-100).
     */
    int finalScore;

    /**
     * Breakdown of scores by rule name.
     * Key: rule name, Value: normalized score (0.0-1.0)
     */
    Map<String, Double> breakdown;
}

