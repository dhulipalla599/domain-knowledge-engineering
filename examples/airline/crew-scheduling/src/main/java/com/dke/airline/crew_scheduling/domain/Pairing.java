package com.dke.airline.crew_scheduling.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * A pairing (trip): a sequence of flights that starts and ends at a crew base.
 * Report and release times bound the duty; block minutes count towards flight-time limits.
 */
@Entity
@Table(name = "pairing")
public class Pairing {

    @Id
    private String code;

    @Column(nullable = false, length = 3)
    private String base;

    @Column(nullable = false)
    private String aircraftType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CrewRank requiredRank;

    @Column(nullable = false)
    private Instant reportTime;

    @Column(nullable = false)
    private Instant releaseTime;

    @Column(nullable = false)
    private int blockMinutes;

    protected Pairing() {
    }

    public Pairing(String code, String base, String aircraftType, CrewRank requiredRank,
                   Instant reportTime, Instant releaseTime, int blockMinutes) {
        if (!releaseTime.isAfter(reportTime)) {
            throw new IllegalArgumentException("releaseTime must be after reportTime");
        }
        this.code = code;
        this.base = base;
        this.aircraftType = aircraftType;
        this.requiredRank = requiredRank;
        this.reportTime = reportTime;
        this.releaseTime = releaseTime;
        this.blockMinutes = blockMinutes;
    }

    public String getCode() { return code; }
    public String getBase() { return base; }
    public String getAircraftType() { return aircraftType; }
    public CrewRank getRequiredRank() { return requiredRank; }
    public Instant getReportTime() { return reportTime; }
    public Instant getReleaseTime() { return releaseTime; }
    public int getBlockMinutes() { return blockMinutes; }
}
