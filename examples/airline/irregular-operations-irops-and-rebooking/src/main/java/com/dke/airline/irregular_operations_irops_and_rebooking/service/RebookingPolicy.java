package com.dke.airline.irregular_operations_irops_and_rebooking.service;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.DisruptionType;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.Flight;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure re-accommodation rules. Thresholds are illustrative: real values come from each airline's
 * waiver policy, conditions of carriage and the passenger-rights rules of the countries involved.
 */
public final class RebookingPolicy {

    /** A delay at least this long triggers re-accommodation, like a cancellation. */
    public static final int SIGNIFICANT_DELAY_MINUTES = 180;
    /** An alternative must depart no later than this after the original scheduled departure. */
    public static final Duration PROTECTION_WINDOW = Duration.ofHours(48);

    private RebookingPolicy() {
    }

    public static boolean requiresReaccommodation(DisruptionType type, int delayMinutes) {
        return type == DisruptionType.CANCELLATION || delayMinutes >= SIGNIFICANT_DELAY_MINUTES;
    }

    /** Returns every reason the candidate is not a valid alternative; empty means it is valid. */
    public static List<String> violations(Flight original, Flight candidate, Instant now) {
        List<String> problems = new ArrayList<>();
        if (candidate.getFlightNumber().equals(original.getFlightNumber())) {
            problems.add("SAME_FLIGHT: " + candidate.getFlightNumber() + " is the disrupted flight");
        }
        if (!candidate.sameRouteAs(original)) {
            problems.add("ROUTE_MISMATCH: " + candidate.getFlightNumber() + " flies " + candidate.route()
                    + ", passenger is booked " + original.route());
        }
        if (!candidate.isOperating()) {
            problems.add("NOT_OPERATING: " + candidate.getFlightNumber() + " is cancelled");
        }
        if (candidate.getSeatsAvailable() <= 0) {
            problems.add("NO_SEATS: " + candidate.getFlightNumber() + " has no seats left");
        }
        Instant departs = candidate.estimatedDeparture();
        if (!departs.isAfter(now)) {
            problems.add("ALREADY_DEPARTED: " + candidate.getFlightNumber() + " has left or is leaving now");
        }
        Instant latest = original.getScheduledDeparture().plus(PROTECTION_WINDOW);
        if (departs.isAfter(latest)) {
            problems.add("OUTSIDE_WINDOW: " + candidate.getFlightNumber() + " departs more than "
                    + PROTECTION_WINDOW.toHours() + "h after the original departure");
        }
        return problems;
    }
}
