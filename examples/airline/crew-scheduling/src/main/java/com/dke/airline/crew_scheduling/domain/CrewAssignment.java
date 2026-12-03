package com.dke.airline.crew_scheduling.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** One crew member rostered on one pairing. The lifecycle is enforced here, not in the controller. */
@Entity
@Table(name = "crew_assignment")
public class CrewAssignment {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crew_member_id")
    private CrewMember crewMember;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pairing_code")
    private Pairing pairing;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status;

    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected CrewAssignment() {
    }

    public CrewAssignment(CrewMember crewMember, Pairing pairing, Instant now) {
        this.crewMember = crewMember;
        this.pairing = pairing;
        this.status = AssignmentStatus.PROPOSED;
        this.updatedAt = now;
    }

    public void moveTo(AssignmentStatus next, Instant now) {
        if (!status.canMoveTo(next)) {
            throw new RuleViolationException(RuleViolationException.Kind.STATE,
                    List.of("ILLEGAL_TRANSITION: cannot move assignment from " + status + " to " + next));
        }
        this.status = next;
        this.updatedAt = now;
    }

    public boolean isActive() {
        return status != AssignmentStatus.REMOVED;
    }

    public UUID getId() { return id; }
    public CrewMember getCrewMember() { return crewMember; }
    public Pairing getPairing() { return pairing; }
    public AssignmentStatus getStatus() { return status; }
    public Instant getUpdatedAt() { return updatedAt; }
}
