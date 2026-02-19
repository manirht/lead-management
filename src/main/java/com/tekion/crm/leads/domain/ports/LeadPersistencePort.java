package com.tekion.crm.leads.domain.ports;

import com.tekion.crm.leads.domain.lead.Lead;
import com.tekion.crm.leads.domain.lead.LeadState;

import java.util.List;
import java.util.Optional;

/**
 * Output port for Lead persistence.
 * All methods are tenant-aware - no findById(String id) allowed.
 * Returns Optional or List - never null.
 */
public interface LeadPersistencePort {

    /**
     * Save a lead.
     *
     * @param lead the lead to save
     * @return the saved lead
     */
    Lead save(Lead lead);

    /**
     * Find a lead by ID and dealer ID (tenant-aware).
     *
     * @param leadId lead ID
     * @param dealerId dealer ID for tenant isolation
     * @return Optional containing the lead if found
     */
    Optional<Lead> findByIdAndDealerId(String leadId, String dealerId);

    /**
     * Find all leads for a dealer in a specific state.
     *
     * @param dealerId dealer ID for tenant isolation
     * @param state the lead state to filter by
     * @return list of matching leads
     */
    List<Lead> findByDealerIdAndState(String dealerId, LeadState state);

    /**
     * Find top leads for a dealer ordered by score.
     *
     * @param dealerId dealer ID for tenant isolation
     * @param limit maximum number of leads to return
     * @return list of leads ordered by score descending
     */
    List<Lead> findByDealerIdOrderByScore(String dealerId, int limit);

    /**
     * Find all leads for a dealer.
     *
     * @param dealerId dealer ID for tenant isolation
     * @return list of all leads for the dealer
     */
    List<Lead> findByDealerId(String dealerId);
}

