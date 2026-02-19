package com.tekion.crm.leads.application.lead;

import com.tekion.crm.leads.application.notification.NotificationRouter;
import com.tekion.crm.leads.domain.lead.Lead;
import com.tekion.crm.leads.domain.lead.LeadState;
import com.tekion.crm.leads.domain.notification.Notification;
import com.tekion.crm.leads.domain.notification.NotificationResult;
import com.tekion.crm.leads.domain.notification.NotificationType;
import com.tekion.crm.leads.domain.ports.LeadPersistencePort;
import com.tekion.crm.leads.domain.scoring.LeadScoringEngine;
import com.tekion.crm.leads.domain.scoring.ScoringResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Application service for Lead operations.
 * Orchestrates domain logic, persistence, scoring, and notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LeadApplicationService {

    private final LeadPersistencePort persistencePort;
    private final LeadScoringEngine scoringEngine;
    private final NotificationRouter notificationRouter;

    /**
     * Create a new lead.
     */
    public Lead createLead(CreateLeadCommand cmd) {
        log.info("Creating lead for dealer: {}", cmd.getDealerId());

        Lead lead = Lead.builder()
                .leadId(UUID.randomUUID().toString())
                .dealerId(cmd.getDealerId())
                .tenantId(cmd.getTenantId())
                .siteId(cmd.getSiteId())
                .firstName(cmd.getFirstName())
                .lastName(cmd.getLastName())
                .email(cmd.getEmail())
                .phone(cmd.getPhone())
                .source(cmd.getSource())
                .state(LeadState.NEW)
                .vehicleInterest(cmd.getVehicleInterest())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // Calculate and apply initial score
        ScoringResult result = scoringEngine.score(lead);
        lead.applyScore(result.getFinalScore());

        Lead savedLead = persistencePort.save(lead);
        log.info("Created lead: {} with score: {}", savedLead.getLeadId(), savedLead.getScore());

        return savedLead;
    }

    /**
     * Transition a lead to a new state.
     */
    public Lead transitionState(String leadId, String dealerId, LeadState targetState) {
        log.info("Transitioning lead {} to state {}", leadId, targetState);

        Lead lead = persistencePort.findByIdAndDealerId(leadId, dealerId)
                .orElseThrow(() -> new LeadNotFoundException(leadId, dealerId));

        lead.transitionTo(targetState);
        return persistencePort.save(lead);
    }

    /**
     * Score a lead and return the result.
     */
    public ScoringResult scoreLead(String leadId, String dealerId) {
        Lead lead = persistencePort.findByIdAndDealerId(leadId, dealerId)
                .orElseThrow(() -> new LeadNotFoundException(leadId, dealerId));

        ScoringResult result = scoringEngine.score(lead);
        lead.applyScore(result.getFinalScore());
        persistencePort.save(lead);

        return result;
    }

    /**
     * Send a notification for a lead.
     */
    public NotificationResult notifyLead(String leadId, String dealerId, 
                                         NotificationType type, String subject, String body) {
        Lead lead = persistencePort.findByIdAndDealerId(leadId, dealerId)
                .orElseThrow(() -> new LeadNotFoundException(leadId, dealerId));

        String recipient = type == NotificationType.EMAIL 
                ? lead.getEmail().getValue() 
                : lead.getPhone().toE164();

        Notification notification = Notification.builder()
                .leadId(leadId)
                .dealerId(dealerId)
                .type(type)
                .subject(subject)
                .body(body)
                .recipient(recipient)
                .build();

        return notificationRouter.route(notification);
    }

    /**
     * Get a lead by ID (tenant-aware).
     */
    public Lead getLead(String leadId, String dealerId) {
        return persistencePort.findByIdAndDealerId(leadId, dealerId)
                .orElseThrow(() -> new LeadNotFoundException(leadId, dealerId));
    }

    /**
     * Get leads by state for a dealer.
     */
    public List<Lead> getLeadsByState(String dealerId, LeadState state) {
        return persistencePort.findByDealerIdAndState(dealerId, state);
    }

    /**
     * Get top scored leads for a dealer.
     */
    public List<Lead> getTopScoredLeads(String dealerId, int limit) {
        return persistencePort.findByDealerIdOrderByScore(dealerId, limit);
    }
}

