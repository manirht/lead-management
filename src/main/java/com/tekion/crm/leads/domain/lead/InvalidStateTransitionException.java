package com.tekion.crm.leads.domain.lead;

/**
 * Domain exception for invalid state transitions.
 * Thrown when attempting an invalid lead state transition.
 */
public class InvalidStateTransitionException extends RuntimeException {

    private final LeadState currentState;
    private final LeadState targetState;

    public InvalidStateTransitionException(LeadState currentState, LeadState targetState) {
        super(String.format("Invalid state transition from %s to %s", currentState, targetState));
        this.currentState = currentState;
        this.targetState = targetState;
    }

    public LeadState getCurrentState() {
        return currentState;
    }

    public LeadState getTargetState() {
        return targetState;
    }
}

