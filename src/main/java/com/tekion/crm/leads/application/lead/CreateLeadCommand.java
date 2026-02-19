package com.tekion.crm.leads.application.lead;

import com.tekion.crm.leads.domain.lead.Email;
import com.tekion.crm.leads.domain.lead.LeadSource;
import com.tekion.crm.leads.domain.lead.PhoneCoordinate;
import com.tekion.crm.leads.domain.lead.VehicleInterest;
import lombok.Builder;
import lombok.Value;

/**
 * Command for creating a new lead.
 */
@Value
@Builder
public class CreateLeadCommand {
    // Tenant context
    String dealerId;
    String tenantId;
    String siteId;

    // Lead details
    String firstName;
    String lastName;
    Email email;
    PhoneCoordinate phone;
    LeadSource source;
    VehicleInterest vehicleInterest;
}

