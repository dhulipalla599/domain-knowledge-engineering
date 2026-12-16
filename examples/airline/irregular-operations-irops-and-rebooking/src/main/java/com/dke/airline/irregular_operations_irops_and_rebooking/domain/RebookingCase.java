package com.dke.airline.irregular_operations_irops_and_rebooking.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.time.Instant;

/** One passenger's re-accommodation after their flight was disrupted. Enforces its own lifecycle. */
@Entity
public class RebookingCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String recordLocator;
    private String passengerName;
    @Enumerated(EnumType.STRING)
    private LoyaltyTier tier;
    private String originalFlightNumber;
    private String protectedFlightNumber;
    private String ticketNumber;
    @Enumerated(EnumType.STRING)
    private RebookingStatus status;
    private Instant createdAt;
    @Version
    private long version;

    protected RebookingCase() {
    }

    public RebookingCase(Booking booking, Instant createdAt) {
        this.recordLocator = booking.getRecordLocator();
        this.passengerName = booking.getPassengerName();
        this.tier = booking.getTier();
        this.originalFlightNumber = booking.getFlightNumber();
        this.ticketNumber = booking.getTicketNumber();
        this.status = RebookingStatus.OPEN;
        this.createdAt = createdAt;
    }

    public void ensureCanMoveTo(RebookingStatus next) {
        if (!status.canMoveTo(next)) {
            throw RuleViolationException.state("ILLEGAL_TRANSITION: case " + id + " cannot go from " + status + " to " + next);
        }
    }

    public void protect(String flightNumber) {
        ensureCanMoveTo(RebookingStatus.PROTECTED);
        this.protectedFlightNumber = flightNumber;
        this.status = RebookingStatus.PROTECTED;
    }

    public void confirm(String reissuedTicketNumber) {
        ensureCanMoveTo(RebookingStatus.CONFIRMED);
        this.ticketNumber = reissuedTicketNumber;
        this.status = RebookingStatus.CONFIRMED;
    }

    public void refund() {
        ensureCanMoveTo(RebookingStatus.REFUNDED);
        this.status = RebookingStatus.REFUNDED;
    }

    public Long getId() { return id; }
    public String getRecordLocator() { return recordLocator; }
    public String getPassengerName() { return passengerName; }
    public LoyaltyTier getTier() { return tier; }
    public String getOriginalFlightNumber() { return originalFlightNumber; }
    public String getProtectedFlightNumber() { return protectedFlightNumber; }
    public String getTicketNumber() { return ticketNumber; }
    public RebookingStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
