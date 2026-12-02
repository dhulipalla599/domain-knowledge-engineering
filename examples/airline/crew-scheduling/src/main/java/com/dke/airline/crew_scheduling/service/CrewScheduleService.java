package com.dke.airline.crew_scheduling.service;

import com.dke.airline.crew_scheduling.domain.AssignmentStatus;
import com.dke.airline.crew_scheduling.domain.CrewAssignment;
import com.dke.airline.crew_scheduling.domain.CrewEvents;
import com.dke.airline.crew_scheduling.domain.CrewMember;
import com.dke.airline.crew_scheduling.domain.Pairing;
import com.dke.airline.crew_scheduling.domain.RuleViolationException;
import com.dke.airline.crew_scheduling.repository.CrewAssignmentRepository;
import com.dke.airline.crew_scheduling.repository.CrewMemberRepository;
import com.dke.airline.crew_scheduling.repository.PairingRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrewScheduleService {

    private final CrewMemberRepository crew;
    private final PairingRepository pairings;
    private final CrewAssignmentRepository assignments;
    private final LegalityRules legality;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public CrewScheduleService(CrewMemberRepository crew, PairingRepository pairings,
                               CrewAssignmentRepository assignments, LegalityRules legality,
                               ApplicationEventPublisher events, Clock clock) {
        this.crew = crew;
        this.pairings = pairings;
        this.assignments = assignments;
        this.legality = legality;
        this.events = events;
        this.clock = clock;
    }

    /** Assigns a crew member to a pairing if, and only if, the result is legal. Idempotent per crew + pairing. */
    @Transactional
    public CrewAssignment assign(String crewId, String pairingCode) {
        CrewMember member = crew.findByIdForUpdate(crewId)
                .orElseThrow(() -> new NotFoundException("Crew member " + crewId + " not found"));
        Pairing pairing = pairings.findById(pairingCode)
                .orElseThrow(() -> new NotFoundException("Pairing " + pairingCode + " not found"));

        List<CrewAssignment> roster = assignments.findRoster(crewId, AssignmentStatus.REMOVED);
        Optional<CrewAssignment> existing = roster.stream()
                .filter(a -> a.getPairing().getCode().equals(pairingCode))
                .findFirst();
        if (existing.isPresent()) {
            return existing.get();
        }

        List<String> violations = legality.check(member, pairing,
                roster.stream().map(CrewAssignment::getPairing).toList());
        if (!violations.isEmpty()) {
            throw new RuleViolationException(RuleViolationException.Kind.LEGALITY, violations);
        }

        Instant now = clock.instant();
        CrewAssignment saved = assignments.save(new CrewAssignment(member, pairing, now));
        events.publishEvent(new CrewEvents.AssignmentProposed(saved.getId(), crewId, pairingCode, now));
        return saved;
    }

    @Transactional
    public CrewAssignment publish(UUID id) {
        CrewAssignment a = load(id);
        Instant now = clock.instant();
        a.moveTo(AssignmentStatus.PUBLISHED, now);
        events.publishEvent(new CrewEvents.AssignmentPublished(id, crewId(a), a.getPairing().getCode(), now));
        return a;
    }

    @Transactional
    public CrewAssignment acknowledge(UUID id) {
        CrewAssignment a = load(id);
        Instant now = clock.instant();
        a.moveTo(AssignmentStatus.ACKNOWLEDGED, now);
        events.publishEvent(new CrewEvents.AssignmentAcknowledged(id, crewId(a), a.getPairing().getCode(), now));
        return a;
    }

    @Transactional
    public CrewAssignment remove(UUID id, String reason) {
        CrewAssignment a = load(id);
        Instant now = clock.instant();
        a.moveTo(AssignmentStatus.REMOVED, now);
        events.publishEvent(new CrewEvents.AssignmentRemoved(id, crewId(a), a.getPairing().getCode(), reason, now));
        return a;
    }

    @Transactional(readOnly = true)
    public List<CrewAssignment> roster(String crewId) {
        if (!crew.existsById(crewId)) {
            throw new NotFoundException("Crew member " + crewId + " not found");
        }
        return assignments.findRoster(crewId, AssignmentStatus.REMOVED);
    }

    private CrewAssignment load(UUID id) {
        return assignments.findWithDetailsById(id)
                .orElseThrow(() -> new NotFoundException("Assignment " + id + " not found"));
    }

    private static String crewId(CrewAssignment a) {
        return a.getCrewMember().getId();
    }
}
