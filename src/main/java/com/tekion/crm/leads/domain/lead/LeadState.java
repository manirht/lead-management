package com.tekion.crm.leads.domain.lead;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Lead state enumeration with behavior.
 * Implements state machine logic for valid transitions.
 */
@Getter
@RequiredArgsConstructor
public enum LeadState {
    NEW(false, "New"),
    CONTACTED(false, "Contacted"),
    QUALIFIED(false, "Qualified"),
    CONVERTED(true, "Converted"),
    LOST(true, "Lost");

    private final boolean terminal;
    private final String displayName;

    /**
     * Check if transition to target state is valid.
     * Terminal states cannot transition to any other state.
     *
     * Valid transitions:
     * - NEW -> CONTACTED, LOST
     * - CONTACTED -> QUALIFIED, LOST
     * - QUALIFIED -> CONVERTED, LOST
     * - CONVERTED -> (none - terminal)
     * - LOST -> (none - terminal)
     *
     * @param target the target state
     * @return true if transition is valid
     */
    public boolean canTransitionTo(LeadState target) {
        if (this.terminal) {
            return false;
        }
        return switch (this) {
            case NEW -> target == CONTACTED || target == LOST;
            case CONTACTED -> target == QUALIFIED || target == LOST;
            case QUALIFIED -> target == CONVERTED || target == LOST;
            default -> false;
        };
    }
}

