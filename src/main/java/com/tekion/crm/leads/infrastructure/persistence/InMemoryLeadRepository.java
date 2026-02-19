package com.tekion.crm.leads.infrastructure.persistence;

import com.tekion.crm.leads.domain.lead.Lead;
import com.tekion.crm.leads.domain.lead.LeadState;
import com.tekion.crm.leads.domain.ports.LeadPersistencePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory implementation of LeadPersistencePort.
 * Uses ConcurrentHashMap for thread safety.
 * Key format: dealerId:leadId for tenant isolation.
 */
@Repository
@Slf4j
public class InMemoryLeadRepository implements LeadPersistencePort {

    private final ConcurrentMap<String, Lead> store = new ConcurrentHashMap<>();

    private String key(String dealerId, String leadId) {
        return dealerId + ":" + leadId;
    }

    @Override
    public Lead save(Lead lead) {
        String key = key(lead.getDealerId(), lead.getLeadId());
        store.put(key, lead);
        log.debug("Saved lead: {}", key);
        return lead;
    }

    @Override
    public Optional<Lead> findByIdAndDealerId(String leadId, String dealerId) {
        String key = key(dealerId, leadId);
        return Optional.ofNullable(store.get(key));
    }

    @Override
    public List<Lead> findByDealerIdAndState(String dealerId, LeadState state) {
        return store.values().stream()
                .filter(lead -> dealerId.equals(lead.getDealerId()))
                .filter(lead -> state.equals(lead.getState()))
                .toList();
    }

    @Override
    public List<Lead> findByDealerIdOrderByScore(String dealerId, int limit) {
        return store.values().stream()
                .filter(lead -> dealerId.equals(lead.getDealerId()))
                .sorted(Comparator.comparingInt((Lead l) -> 
                        l.getScore() != null ? l.getScore() : 0).reversed())
                .limit(limit)
                .toList();
    }

    @Override
    public List<Lead> findByDealerId(String dealerId) {
        return store.values().stream()
                .filter(lead -> dealerId.equals(lead.getDealerId()))
                .toList();
    }

    /**
     * Clear all data (useful for testing).
     */
    public void clear() {
        store.clear();
    }

    /**
     * Get total count of leads (useful for testing/monitoring).
     */
    public int count() {
        return store.size();
    }
}

