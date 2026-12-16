package com.dke.airline.irregular_operations_irops_and_rebooking.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.time.Instant;

/**
 * One dated flight leg with its remaining seat inventory. Real systems key a leg by
 * carrier + flight number + departure date; this example keeps flight numbers unique.
 */
@Entity
public class Flight {

    @Id
    private Long id;
    private String flightNumber;
    private String origin;
    private String destination;
    private Instant scheduledDeparture;
    private int delayMinutes;
    private int seatsAvailable;
    @Enumerated(EnumType.STRING)
    private FlightStatus status;
    @Version
    private long version;

    protected Flight() {
    }

    public Flight(Long id, String flightNumber, String origin, String destination,
                  Instant scheduledDeparture, int seatsAvailable) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.scheduledDeparture = scheduledDeparture;
        this.seatsAvailable = seatsAvailable;
        this.status = FlightStatus.SCHEDULED;
    }

    public void cancel() {
        if (status == FlightStatus.CANCELLED) {
            throw RuleViolationException.state("ALREADY_CANCELLED: " + flightNumber + " is already cancelled");
        }
        status = FlightStatus.CANCELLED;
    }

    public void delay(int minutes) {
        if (status == FlightStatus.CANCELLED) {
            throw RuleViolationException.state("ALREADY_CANCELLED: cannot delay cancelled flight " + flightNumber);
        }
        delayMinutes = minutes;
        status = FlightStatus.DELAYED;
    }

    public void holdSeat() {
        if (seatsAvailable <= 0) {
            throw RuleViolationException.state("NO_SEATS: " + flightNumber + " is full");
        }
        seatsAvailable--;
    }

    public void releaseSeat() {
        seatsAvailable++;
    }

    public boolean isOperating() {
        return status != FlightStatus.CANCELLED;
    }

    public boolean sameRouteAs(Flight other) {
        return origin.equals(other.origin) && destination.equals(other.destination);
    }

    public Instant estimatedDeparture() {
        return scheduledDeparture.plusSeconds(delayMinutes * 60L);
    }

    public String route() {
        return origin + "-" + destination;
    }

    public Long getId() { return id; }
    public String getFlightNumber() { return flightNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public Instant getScheduledDeparture() { return scheduledDeparture; }
    public int getDelayMinutes() { return delayMinutes; }
    public int getSeatsAvailable() { return seatsAvailable; }
    public FlightStatus getStatus() { return status; }
}
