package com.dke.telecom.service_assurance_and_outage_management.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** A raw alarm from a network element, kept for audit and linked to the incident it was correlated into. */
@Entity
@Table(name = "alarm")
public class Alarm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifier assigned by the element manager; makes ingestion idempotent. */
    @Column(nullable = false, unique = true, length = 64)
    private String sourceAlarmId;

    @Column(nullable = false, length = 32)
    private String siteId;

    @Column(nullable = false, length = 64)
    private String alarmType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AlarmSeverity severity;

    @Column(nullable = false)
    private Instant raisedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    protected Alarm() {
    }

    public Alarm(String sourceAlarmId, String siteId, String alarmType, AlarmSeverity severity,
                 Instant raisedAt, Incident incident) {
        this.sourceAlarmId = sourceAlarmId;
        this.siteId = siteId;
        this.alarmType = alarmType;
        this.severity = severity;
        this.raisedAt = raisedAt;
        this.incident = incident;
    }

    public Long getId() { return id; }
    public String getSourceAlarmId() { return sourceAlarmId; }
    public String getSiteId() { return siteId; }
    public String getAlarmType() { return alarmType; }
    public AlarmSeverity getSeverity() { return severity; }
    public Instant getRaisedAt() { return raisedAt; }
    public Incident getIncident() { return incident; }
}
