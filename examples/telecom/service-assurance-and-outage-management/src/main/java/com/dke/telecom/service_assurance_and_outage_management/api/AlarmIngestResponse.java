package com.dke.telecom.service_assurance_and_outage_management.api;

import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentStatus;
import com.dke.telecom.service_assurance_and_outage_management.domain.Priority;
import com.dke.telecom.service_assurance_and_outage_management.service.AssuranceService.IngestResult;

public record AlarmIngestResponse(Long alarmId, Long incidentId, String correlation,
                                  IncidentStatus incidentStatus, Priority priority, int alarmCount) {

    static AlarmIngestResponse from(IngestResult r) {
        return new AlarmIngestResponse(r.alarm().getId(), r.incident().getId(), r.correlation().name(),
                r.incident().getStatus(), r.incident().getPriority(), r.incident().getAlarmCount());
    }
}
