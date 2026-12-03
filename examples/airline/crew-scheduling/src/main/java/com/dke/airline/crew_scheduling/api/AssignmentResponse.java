package com.dke.airline.crew_scheduling.api;

import com.dke.airline.crew_scheduling.domain.AssignmentStatus;
import com.dke.airline.crew_scheduling.domain.CrewAssignment;
import java.time.Instant;
import java.util.UUID;

public record AssignmentResponse(UUID id, String crewId, String pairingCode, String aircraftType,
                                 Instant reportTime, Instant releaseTime, AssignmentStatus status) {

    static AssignmentResponse from(CrewAssignment a) {
        return new AssignmentResponse(a.getId(), a.getCrewMember().getId(), a.getPairing().getCode(),
                a.getPairing().getAircraftType(), a.getPairing().getReportTime(),
                a.getPairing().getReleaseTime(), a.getStatus());
    }
}
