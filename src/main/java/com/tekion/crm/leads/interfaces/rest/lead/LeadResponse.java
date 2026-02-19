package com.tekion.crm.leads.interfaces.rest.lead;

import com.tekion.crm.leads.domain.lead.Lead;
import com.tekion.crm.leads.domain.lead.LeadSource;
import com.tekion.crm.leads.domain.lead.LeadState;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Response DTO for lead data.
 */
@Data
@Builder
public class LeadResponse {
    private String leadId;
    private String dealerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LeadSource source;
    private LeadState state;
    private String stateDisplayName;
    private Integer score;
    private VehicleInterestResponse vehicleInterest;
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    public static class VehicleInterestResponse {
        private String make;
        private String model;
        private int year;
        private BigDecimal tradeInValue;
    }

    public static LeadResponse from(Lead lead) {
        LeadResponseBuilder builder = LeadResponse.builder()
                .leadId(lead.getLeadId())
                .dealerId(lead.getDealerId())
                .firstName(lead.getFirstName())
                .lastName(lead.getLastName())
                .email(lead.getEmail() != null ? lead.getEmail().getValue() : null)
                .phone(lead.getPhone() != null ? lead.getPhone().toE164() : null)
                .source(lead.getSource())
                .state(lead.getState())
                .stateDisplayName(lead.getState() != null ? lead.getState().getDisplayName() : null)
                .score(lead.getScore())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt());

        if (lead.getVehicleInterest() != null) {
            builder.vehicleInterest(VehicleInterestResponse.builder()
                    .make(lead.getVehicleInterest().getMake())
                    .model(lead.getVehicleInterest().getModel())
                    .year(lead.getVehicleInterest().getYear())
                    .tradeInValue(lead.getVehicleInterest().getTradeInValue())
                    .build());
        }

        return builder.build();
    }
}

