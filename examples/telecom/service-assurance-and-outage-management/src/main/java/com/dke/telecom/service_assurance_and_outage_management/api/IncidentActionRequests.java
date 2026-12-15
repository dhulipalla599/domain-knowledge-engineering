package com.dke.telecom.service_assurance_and_outage_management.api;

import jakarta.validation.constraints.NotBlank;

/** Bodies for the incident action endpoints. */
public final class IncidentActionRequests {

    private IncidentActionRequests() {
    }

    public record AcknowledgeRequest(@NotBlank String assignee) {
    }

    /** rootCauseCode is checked by the service so a missing one returns the ROOT_CAUSE_REQUIRED rule. */
    public record RestoreRequest(String rootCauseCode) {
    }
}
