package com.tekion.crm.leads.interfaces.rest.lead;

import com.tekion.crm.leads.application.lead.CreateLeadCommand;
import com.tekion.crm.leads.application.lead.LeadApplicationService;
import com.tekion.crm.leads.domain.lead.Email;
import com.tekion.crm.leads.domain.lead.Lead;
import com.tekion.crm.leads.domain.lead.LeadState;
import com.tekion.crm.leads.domain.lead.PhoneCoordinate;
import com.tekion.crm.leads.domain.lead.VehicleInterest;
import com.tekion.crm.leads.domain.notification.NotificationResult;
import com.tekion.crm.leads.domain.scoring.ScoringResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Lead operations.
 * Driving adapter in hexagonal architecture.
 */
@RestController
@RequestMapping("/leads")
@RequiredArgsConstructor
@Slf4j
public class LeadController {

    private final LeadApplicationService leadService;

    private static final String DEALER_ID_HEADER = "X-Dealer-Id";
    private static final String TENANT_ID_HEADER = "X-Tenant-Id";
    private static final String SITE_ID_HEADER = "X-Site-Id";

    /**
     * Create a new lead.
     */
    @PostMapping
    public ResponseEntity<LeadResponse> createLead(
            @RequestHeader(DEALER_ID_HEADER) String dealerId,
            @RequestHeader(value = TENANT_ID_HEADER, required = false) String tenantId,
            @RequestHeader(value = SITE_ID_HEADER, required = false) String siteId,
            @RequestBody @Valid CreateLeadRequest request) {

        log.info("Creating lead for dealer: {}", dealerId);

        // Build vehicle interest if provided
        VehicleInterest vehicleInterest = null;
        if (request.getVehicleMake() != null && request.getVehicleYear() != null) {
            vehicleInterest = new VehicleInterest(
                    request.getVehicleMake(),
                    request.getVehicleModel(),
                    request.getVehicleYear(),
                    request.getTradeInValue()
            );
        }

        CreateLeadCommand command = CreateLeadCommand.builder()
                .dealerId(dealerId)
                .tenantId(tenantId != null ? tenantId : dealerId)
                .siteId(siteId != null ? siteId : "default")
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(new Email(request.getEmail()))
                .phone(new PhoneCoordinate(request.getPhoneCountryCode(), request.getPhone()))
                .source(request.getSource())
                .vehicleInterest(vehicleInterest)
                .build();

        Lead lead = leadService.createLead(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(LeadResponse.from(lead));
    }

    /**
     * Get a lead by ID.
     */
    @GetMapping("/{leadId}")
    public ResponseEntity<LeadResponse> getLead(
            @RequestHeader(DEALER_ID_HEADER) String dealerId,
            @PathVariable String leadId) {

        Lead lead = leadService.getLead(leadId, dealerId);
        return ResponseEntity.ok(LeadResponse.from(lead));
    }

    /**
     * Transition lead state.
     */
    @PostMapping("/{leadId}/state")
    public ResponseEntity<LeadResponse> transitionState(
            @RequestHeader(DEALER_ID_HEADER) String dealerId,
            @PathVariable String leadId,
            @RequestBody @Valid StateTransitionRequest request) {

        Lead lead = leadService.transitionState(leadId, dealerId, request.getTargetState());
        return ResponseEntity.ok(LeadResponse.from(lead));
    }

    /**
     * Score a lead.
     */
    @PostMapping("/{leadId}/score")
    public ResponseEntity<ScoringResult> scoreLead(
            @RequestHeader(DEALER_ID_HEADER) String dealerId,
            @PathVariable String leadId) {

        ScoringResult result = leadService.scoreLead(leadId, dealerId);
        return ResponseEntity.ok(result);
    }

    /**
     * Send a notification to a lead.
     */
    @PostMapping("/{leadId}/notify")
    public ResponseEntity<NotificationResult> notifyLead(
            @RequestHeader(DEALER_ID_HEADER) String dealerId,
            @PathVariable String leadId,
            @RequestBody @Valid NotificationRequest request) {

        NotificationResult result = leadService.notifyLead(
                leadId, dealerId, request.getType(), request.getSubject(), request.getBody());
        return ResponseEntity.ok(result);
    }

    /**
     * Get leads by state.
     */
    @GetMapping
    public ResponseEntity<List<LeadResponse>> getLeadsByState(
            @RequestHeader(DEALER_ID_HEADER) String dealerId,
            @RequestParam(required = false) LeadState state) {

        List<Lead> leads = state != null 
                ? leadService.getLeadsByState(dealerId, state)
                : leadService.getTopScoredLeads(dealerId, 100);

        return ResponseEntity.ok(leads.stream().map(LeadResponse::from).toList());
    }

    /**
     * Get top scored leads.
     */
    @GetMapping("/top")
    public ResponseEntity<List<LeadResponse>> getTopScoredLeads(
            @RequestHeader(DEALER_ID_HEADER) String dealerId,
            @RequestParam(defaultValue = "10") int limit) {

        List<Lead> leads = leadService.getTopScoredLeads(dealerId, limit);
        return ResponseEntity.ok(leads.stream().map(LeadResponse::from).toList());
    }
}

