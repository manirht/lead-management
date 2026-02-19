package com.tekion.crm.leads.application.lead;

/**
 * Exception thrown when a lead is not found.
 */
public class LeadNotFoundException extends RuntimeException {

    private final String leadId;
    private final String dealerId;

    public LeadNotFoundException(String leadId, String dealerId) {
        super(String.format("Lead not found: leadId=%s, dealerId=%s", leadId, dealerId));
        this.leadId = leadId;
        this.dealerId = dealerId;
    }

    public String getLeadId() {
        return leadId;
    }

    public String getDealerId() {
        return dealerId;
    }
}

