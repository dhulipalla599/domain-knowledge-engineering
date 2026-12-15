package com.dke.telecom.service_assurance_and_outage_management.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** One customer-affecting outage at a cell site; many alarms correlate into it. */
@Entity
@Table(name = "incident")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String siteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private IncidentStatus status = IncidentStatus.DETECTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 4)
    private Priority priority;

    @Column(nullable = false)
    private int impactedSubscribers;

    @Column(nullable = false)
    private int alarmCount;

    private String assignee;

    private String rootCauseCode;

    @Column(nullable = false)
    private Instant detectedAt;

    private Instant restoredAt;

    protected Incident() {
    }

    public Incident(String siteId, Priority priority, int impactedSubscribers, Instant detectedAt) {
        this.siteId = siteId;
        this.priority = priority;
        this.impactedSubscribers = impactedSubscribers;
        this.detectedAt = detectedAt;
        this.alarmCount = 1;
    }

    /** The only way status changes: illegal moves are refused here, not in callers. */
    private void transitionTo(IncidentStatus target) {
        if (!status.canMoveTo(target)) {
            throw new IllegalIncidentStateException(id, status, target);
        }
        this.status = target;
    }

    /** A further alarm joins this incident; priority may escalate but never auto-downgrades. */
    public void correlate(Priority alarmPriority) {
        alarmCount++;
        if (alarmPriority.isHigherThan(priority)) {
            priority = alarmPriority;
        }
    }

    /** The fault came back soon after restoration: reopen instead of opening a new ticket. */
    public void reopen(Priority alarmPriority) {
        transitionTo(IncidentStatus.DETECTED);
        restoredAt = null;
        rootCauseCode = null;
        correlate(alarmPriority);
    }

    public void acknowledge(String assignee) {
        transitionTo(IncidentStatus.ACKNOWLEDGED);
        this.assignee = assignee;
    }

    public void restore(String rootCauseCode, Instant restoredAt) {
        transitionTo(IncidentStatus.RESTORED);
        this.rootCauseCode = rootCauseCode;
        this.restoredAt = restoredAt;
    }

    public void close() {
        transitionTo(IncidentStatus.CLOSED);
    }

    public Long getId() { return id; }
    public String getSiteId() { return siteId; }
    public IncidentStatus getStatus() { return status; }
    public Priority getPriority() { return priority; }
    public int getImpactedSubscribers() { return impactedSubscribers; }
    public int getAlarmCount() { return alarmCount; }
    public String getAssignee() { return assignee; }
    public String getRootCauseCode() { return rootCauseCode; }
    public Instant getDetectedAt() { return detectedAt; }
    public Instant getRestoredAt() { return restoredAt; }
}
