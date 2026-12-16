package com.dke.airline.irregular_operations_irops_and_rebooking.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/** A passenger's ticketed segment on a flight (a simplified PNR segment). */
@Entity
public class Booking {

    @Id
    private Long id;
    private String recordLocator;
    private String passengerName;
    private String flightNumber;
    @Enumerated(EnumType.STRING)
    private LoyaltyTier tier;
    private String ticketNumber;

    protected Booking() {
    }

    public Booking(Long id, String recordLocator, String passengerName, String flightNumber,
                   LoyaltyTier tier, String ticketNumber) {
        this.id = id;
        this.recordLocator = recordLocator;
        this.passengerName = passengerName;
        this.flightNumber = flightNumber;
        this.tier = tier;
        this.ticketNumber = ticketNumber;
    }

    public Long getId() { return id; }
    public String getRecordLocator() { return recordLocator; }
    public String getPassengerName() { return passengerName; }
    public String getFlightNumber() { return flightNumber; }
    public LoyaltyTier getTier() { return tier; }
    public String getTicketNumber() { return ticketNumber; }
}
