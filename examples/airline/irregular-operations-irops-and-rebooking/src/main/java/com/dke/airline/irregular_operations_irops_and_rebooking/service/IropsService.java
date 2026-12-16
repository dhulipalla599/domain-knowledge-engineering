package com.dke.airline.irregular_operations_irops_and_rebooking.service;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.Booking;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.DisruptionType;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.Flight;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.FlightDisrupted;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.PassengerProtected;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.RebookingConfirmed;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.IropsEvents.RefundRequested;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.RebookingCase;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.RebookingStatus;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.RuleViolationException;
import com.dke.airline.irregular_operations_irops_and_rebooking.integration.TicketingGateway;
import com.dke.airline.irregular_operations_irops_and_rebooking.repository.BookingRepository;
import com.dke.airline.irregular_operations_irops_and_rebooking.repository.FlightRepository;
import com.dke.airline.irregular_operations_irops_and_rebooking.repository.RebookingCaseRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IropsService {

    public record DisruptionOutcome(Flight flight, List<RebookingCase> cases) {
    }

    private final FlightRepository flights;
    private final BookingRepository bookings;
    private final RebookingCaseRepository cases;
    private final TicketingGateway ticketing;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public IropsService(FlightRepository flights, BookingRepository bookings, RebookingCaseRepository cases,
                        TicketingGateway ticketing, ApplicationEventPublisher events, Clock clock) {
        this.flights = flights;
        this.bookings = bookings;
        this.cases = cases;
        this.ticketing = ticketing;
        this.events = events;
        this.clock = clock;
    }

    /** Applies a delay or cancellation and auto-protects affected passengers in priority order. */
    @Transactional
    public DisruptionOutcome declareDisruption(String flightNumber, DisruptionType type, int delayMinutes, String reason) {
        Flight flight = flight(flightNumber);
        if (type == DisruptionType.DELAY && delayMinutes <= 0) {
            throw new RuleViolationException(RuleViolationException.Kind.RULE,
                    List.of("DELAY_MINUTES_REQUIRED: a delay must be at least 1 minute"));
        }
        if (type == DisruptionType.CANCELLATION) {
            flight.cancel();
        } else {
            flight.delay(delayMinutes);
        }
        Instant now = clock.instant();
        events.publishEvent(new FlightDisrupted(flightNumber, type, flight.getDelayMinutes(), reason, now));

        if (RebookingPolicy.requiresReaccommodation(type, delayMinutes)) {
            List<Flight> candidates = flights.findByOriginAndDestinationOrderByScheduledDepartureAsc(
                    flight.getOrigin(), flight.getDestination());
            bookings.findByFlightNumber(flightNumber).stream()
                    .filter(b -> !cases.existsByRecordLocatorAndOriginalFlightNumber(b.getRecordLocator(), flightNumber))
                    .sorted(Comparator.comparing(Booking::getTier).thenComparing(Booking::getId))
                    .forEach(b -> autoProtect(cases.save(new RebookingCase(b, now)), flight, candidates, now));
        }
        return new DisruptionOutcome(flight, cases.findByOriginalFlightNumberOrderByIdAsc(flightNumber));
    }

    /** Agent moves an OPEN case onto a specific flight. The key business rule is enforced here. */
    @Transactional
    public RebookingCase protect(long caseId, String targetFlightNumber) {
        RebookingCase rebooking = rebookingCase(caseId);
        rebooking.ensureCanMoveTo(RebookingStatus.PROTECTED);
        Flight original = flight(rebooking.getOriginalFlightNumber());
        Flight target = flight(targetFlightNumber);
        List<String> problems = RebookingPolicy.violations(original, target, clock.instant());
        if (!problems.isEmpty()) {
            throw new RuleViolationException(RuleViolationException.Kind.RULE, problems);
        }
        holdAndProtect(rebooking, target);
        return rebooking;
    }

    /** Passenger accepts the protected flight: the ticket is reissued and the case is confirmed. */
    @Transactional
    public RebookingCase accept(long caseId) {
        RebookingCase rebooking = rebookingCase(caseId);
        rebooking.ensureCanMoveTo(RebookingStatus.CONFIRMED);
        String newTicket = ticketing.reissue(rebooking.getTicketNumber(), rebooking.getProtectedFlightNumber());
        rebooking.confirm(newTicket);
        events.publishEvent(new RebookingConfirmed(rebooking.getId(), rebooking.getRecordLocator(),
                rebooking.getProtectedFlightNumber(), newTicket, clock.instant()));
        return rebooking;
    }

    /** Passenger declines the alternative and asks for a refund; any held seat goes back to inventory. */
    @Transactional
    public RebookingCase refund(long caseId) {
        RebookingCase rebooking = rebookingCase(caseId);
        rebooking.ensureCanMoveTo(RebookingStatus.REFUNDED);
        Optional.ofNullable(rebooking.getProtectedFlightNumber()).map(this::flight).ifPresent(Flight::releaseSeat);
        rebooking.refund();
        events.publishEvent(new RefundRequested(rebooking.getId(), rebooking.getRecordLocator(),
                rebooking.getTicketNumber(), clock.instant()));
        return rebooking;
    }

    @Transactional(readOnly = true)
    public List<RebookingCase> casesFor(String flightNumber) {
        flight(flightNumber);
        return cases.findByOriginalFlightNumberOrderByIdAsc(flightNumber);
    }

    private void autoProtect(RebookingCase rebooking, Flight original, List<Flight> candidates, Instant now) {
        candidates.stream()
                .filter(c -> RebookingPolicy.violations(original, c, now).isEmpty())
                .min(Comparator.comparing(Flight::estimatedDeparture))
                .ifPresent(target -> holdAndProtect(rebooking, target));
    }

    private void holdAndProtect(RebookingCase rebooking, Flight target) {
        target.holdSeat();
        rebooking.protect(target.getFlightNumber());
        events.publishEvent(new PassengerProtected(rebooking.getId(), rebooking.getRecordLocator(),
                rebooking.getOriginalFlightNumber(), target.getFlightNumber(), clock.instant()));
    }

    private Flight flight(String flightNumber) {
        return flights.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new NotFoundException("Flight " + flightNumber + " not found"));
    }

    private RebookingCase rebookingCase(long id) {
        return cases.findById(id).orElseThrow(() -> new NotFoundException("Rebooking case " + id + " not found"));
    }
}
