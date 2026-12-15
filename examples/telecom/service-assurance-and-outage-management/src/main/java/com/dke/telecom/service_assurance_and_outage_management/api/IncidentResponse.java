package com.dke.telecom.service_assurance_and_outage_management.api;

import com.dke.telecom.service_assurance_and_outage_management.domain.Incident;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentStatus;
import com.dke.telecom.service_assurance_and_outage_management.domain.Priority;
import java.time.Instant;

public record IncidentResponse(Long id, String siteId, IncidentStatus status, Priority priority,
                               int impactedSubscribers, int alarmCount, String assignee,
                               String rootCauseCode, Instant detectedAt, Instant restoredAt) {

    static IncidentResponse from(Incident i) {
        return new IncidentResponse(i.getId(), i.getSiteId(), i.getStatus(), i.getPriority(),
                i.getImpactedSubscribers(), i.getAlarmCount(), i.getAssignee(), i.getRootCauseCode(),
                i.getDetectedAt(), i.getRestoredAt());
    }
}
