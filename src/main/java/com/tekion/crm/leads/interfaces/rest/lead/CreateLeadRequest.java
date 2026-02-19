package com.tekion.crm.leads.interfaces.rest.lead;

import com.tekion.crm.leads.domain.lead.LeadSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Request DTO for creating a lead.
 */
@Data
public class CreateLeadRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Phone is required")
    private String phone;

    private String phoneCountryCode;

    @NotNull(message = "Lead source is required")
    private LeadSource source;

    // Vehicle interest fields
    private String vehicleMake;
    private String vehicleModel;
    private Integer vehicleYear;
    private BigDecimal tradeInValue;
}

