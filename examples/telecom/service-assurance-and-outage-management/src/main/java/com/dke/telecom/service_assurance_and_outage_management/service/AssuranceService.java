package com.dke.telecom.service_assurance_and_outage_management.service;

import com.dke.telecom.service_assurance_and_outage_management.domain.Alarm;
import com.dke.telecom.service_assurance_and_outage_management.domain.AlarmSeverity;
import com.dke.telecom.service_assurance_and_outage_management.domain.Incident;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentClosed;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentOpened;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentRestored;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentEvents.IncidentUpdated;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentStatus;
import com.dke.telecom.service_assurance_and_outage_management.domain.Priority;
import com.dke.telecom.service_assurance_and_outage_management.integration.ServiceImpactGateway;
import com.dke.telecom.service_assurance_and_outage_management.repository.AlarmRepository;
import com.dke.telecom.service_assurance_and_outage_management.repository.IncidentRepository;
import com.dke.telecom.service_assurance_and_outage_management.service.IncidentPolicy.Correlation;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssuranceService {

    public record IngestResult(Alarm alarm, Incident incident, Correlation correlation) {
    }

    private final IncidentRepository incidents;
    private final AlarmRepository alarms;
    private final IncidentPolicy policy;
    private final ServiceImpactGateway impact;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public AssuranceService(IncidentRepository incidents, AlarmRepository alarms, IncidentPolicy policy,
                            ServiceImpactGateway impact, ApplicationEventPublisher events, Clock clock) {
        this.incidents = incidents;
        this.alarms = alarms;
        this.policy = policy;
        this.impact = impact;
        this.events = events;
        this.clock = clock;
    }

    /** Idempotent alarm ingestion: dedupe, validate time, then correlate into one incident per site. */
    @Transactional
    public IngestResult ingestAlarm(String sourceAlarmId, String siteId, String alarmType,
                                    AlarmSeverity severity, Instant raisedAt) {
        Optional<Alarm> existing = alarms.findBySourceAlarmId(sourceAlarmId);
        if (existing.isPresent()) {
            return new IngestResult(existing.get(), existing.get().getIncident(), Correlation.DUPLICATE);
        }
        policy.checkEventTime(raisedAt);

        int impacted = impact.impactedSubscribers(siteId);
        Priority alarmPriority = policy.priorityFor(severity, impacted);
        Optional<Incident> candidate =
                incidents.findFirstBySiteIdAndStatusNotOrderByDetectedAtDesc(siteId, IncidentStatus.CLOSED);
        Correlation correlation = policy.decide(candidate, raisedAt);

        Incident incident = switch (correlation) {
            case NEW_INCIDENT -> incidents.save(new Incident(siteId, alarmPriority, impacted, raisedAt));
            case CORRELATED -> { candidate.get().correlate(alarmPriority); yield candidate.get(); }
            case REOPENED -> { candidate.get().reopen(alarmPriority); yield candidate.get(); }
            case DUPLICATE -> throw new IllegalStateException("handled above");
        };
        Alarm alarm = alarms.save(new Alarm(sourceAlarmId, siteId, alarmType, severity, raisedAt, incident));

        if (correlation == Correlation.NEW_INCIDENT) {
            events.publishEvent(new IncidentOpened(incident.getId(), siteId, incident.getPriority(),
                    impacted, incident.getDetectedAt()));
        } else {
            events.publishEvent(new IncidentUpdated(incident.getId(), correlation.name(), incident.getStatus(),
                    incident.getPriority(), incident.getAlarmCount()));
        }
        return new IngestResult(alarm, incident, correlation);
    }

    @Transactional
    public Incident acknowledge(Long id, String assignee) {
        Incident incident = get(id);
        incident.acknowledge(assignee);
        events.publishEvent(new IncidentUpdated(id, "ACKNOWLEDGED", incident.getStatus(),
                incident.getPriority(), incident.getAlarmCount()));
        return incident;
    }

    /** Service is back: a root cause is mandatory so problem management and SLA reports can use it. */
    @Transactional
    public Incident restore(Long id, String rootCauseCode) {
        Incident incident = get(id);
        if (rootCauseCode == null || rootCauseCode.isBlank()) {
            throw new AssuranceRuleViolation("ROOT_CAUSE_REQUIRED",
                    "Incident " + id + " cannot be restored without a root cause code");
        }
        incident.restore(rootCauseCode, clock.instant());
        events.publishEvent(new IncidentRestored(id, incident.getSiteId(), rootCauseCode,
                incident.getImpactedSubscribers(), incident.getRestoredAt()));
        return incident;
    }

    @Transactional
    public Incident close(Long id) {
        Incident incident = get(id);
        incident.close();
        events.publishEvent(new IncidentClosed(id, incident.getDetectedAt(), incident.getRestoredAt()));
        return incident;
    }

    @Transactional(readOnly = true)
    public Incident get(Long id) {
        return incidents.findById(id).orElseThrow(() -> new IncidentNotFound(id));
    }

    @Transactional(readOnly = true)
    public List<Incident> list(IncidentStatus status) {
        return status == null ? incidents.findAll() : incidents.findByStatusOrderByPriorityAscDetectedAtAsc(status);
    }
}
