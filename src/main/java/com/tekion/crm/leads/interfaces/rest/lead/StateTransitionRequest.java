package com.tekion.crm.leads.interfaces.rest.lead;

import com.tekion.crm.leads.domain.lead.LeadState;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request DTO for state transition.
 */
@Data
public class StateTransitionRequest {

    @NotNull(message = "Target state is required")
    private LeadState targetState;
}

