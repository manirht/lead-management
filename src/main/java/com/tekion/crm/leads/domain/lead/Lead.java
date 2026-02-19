package com.tekion.crm.leads.domain.lead;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Lead entity - the core domain object.
 * Multi-tenant with dealerId, tenantId, siteId.
 * No Spring dependencies - pure domain object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Lead {
    // Identifiers
    private String leadId;
    private String dealerId;
    private String tenantId;
    private String siteId;

    // Person info
    private String firstName;
    private String lastName;
    private Email email;
    private PhoneCoordinate phone;

    // Business info
    private LeadSource source;
    private LeadState state;
    private VehicleInterest vehicleInterest;
    private Integer score; // Calculated score (optional storage)

    // Audit fields
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Transition the lead to a new state.
     * Validates the transition using state machine rules.
     *
     * @param targetState the target state
     * @throws InvalidStateTransitionException if transition is not valid
     */
    public void transitionTo(LeadState targetState) {
        if (!state.canTransitionTo(targetState)) {
            throw new InvalidStateTransitionException(state, targetState);
        }
        this.state = targetState;
        this.updatedAt = Instant.now();
    }

    /**
     * Update contact information.
     *
     * @param newEmail new email address
     * @param newPhone new phone coordinate
     */
    public void updateContactInfo(Email newEmail, PhoneCoordinate newPhone) {
        if (newEmail != null) {
            this.email = newEmail;
        }
        if (newPhone != null) {
            this.phone = newPhone;
        }
        this.updatedAt = Instant.now();
    }

    /**
     * Apply a calculated score to the lead.
     * Clamps the score to valid range (0-100).
     *
     * @param score the calculated score
     */
    public void applyScore(int score) {
        // Clamp score to valid range
        this.score = Math.max(0, Math.min(100, score));
        this.updatedAt = Instant.now();
    }

    /**
     * Get the full name of the lead.
     *
     * @return full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}

