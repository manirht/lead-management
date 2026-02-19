package com.tekion.crm.leads.domain.scoring;

import com.tekion.crm.leads.domain.lead.Lead;

/**
 * Interface for lead scoring rules.
 * Strategy pattern - each rule evaluates a different aspect of the lead.
 */
public interface ScoringRule {

    /**
     * Get the unique name of this rule.
     *
     * @return rule name
     */
    String getName();

    /**
     * Get the weight of this rule (percentage of total score).
     *
     * @return weight as integer (e.g., 20 for 20%)
     */
    int getWeight();

    /**
     * Evaluate the lead according to this rule.
     *
     * @param lead the lead to evaluate
     * @return score between 0.0 and 1.0
     */
    double evaluate(Lead lead);
}

