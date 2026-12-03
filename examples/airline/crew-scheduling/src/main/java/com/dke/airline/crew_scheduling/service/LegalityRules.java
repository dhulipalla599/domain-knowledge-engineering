package com.dke.airline.crew_scheduling.service;

import com.dke.airline.crew_scheduling.domain.CrewMember;
import com.dke.airline.crew_scheduling.domain.Pairing;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Crew legality checks. The limits are illustrative: real values come from the regulator
 * (e.g. FAA Part 117, EASA ORO.FTL) and the labour agreement, and differ by airline and crew type.
 */
@Component
public class LegalityRules {

    static final Duration MIN_REST = Duration.ofHours(10);
    static final Duration MAX_BLOCK_IN_WINDOW = Duration.ofHours(100);
    static final Duration ROLLING_WINDOW = Duration.ofDays(28);

    /** Returns every violation found; an empty list means the assignment is legal. */
    public List<String> check(CrewMember crew, Pairing candidate, List<Pairing> rostered) {
        List<String> violations = new ArrayList<>();

        if (crew.getCrewRank() != candidate.getRequiredRank()
                || !crew.getQualifiedType().equals(candidate.getAircraftType())) {
            violations.add("NOT_QUALIFIED: " + crew.getCrewRank() + " on " + crew.getQualifiedType()
                    + " cannot fly " + candidate.getRequiredRank() + " on " + candidate.getAircraftType());
        }
        if (!crew.getBase().equals(candidate.getBase())) {
            violations.add("BASE_MISMATCH: crew based at " + crew.getBase()
                    + ", pairing starts at " + candidate.getBase());
        }

        for (Pairing other : rostered) {
            Duration gap = gapBetween(other, candidate);
            if (gap.isNegative()) {
                violations.add("OVERLAP: pairing overlaps " + other.getCode());
            } else if (gap.compareTo(MIN_REST) < 0) {
                violations.add("MIN_REST: only " + gap.toHours() + "h rest next to " + other.getCode()
                        + ", minimum is " + MIN_REST.toHours() + "h");
            }
        }

        Instant windowStart = candidate.getReleaseTime().minus(ROLLING_WINDOW);
        long blockInWindow = candidate.getBlockMinutes() + rostered.stream()
                .filter(p -> p.getReportTime().isAfter(windowStart)
                        && p.getReportTime().isBefore(candidate.getReleaseTime()))
                .mapToLong(Pairing::getBlockMinutes)
                .sum();
        if (blockInWindow > MAX_BLOCK_IN_WINDOW.toMinutes()) {
            violations.add("FLIGHT_TIME_LIMIT: " + blockInWindow / 60 + "h block in 28 days exceeds "
                    + MAX_BLOCK_IN_WINDOW.toHours() + "h");
        }
        return violations;
    }

    /** Rest between two duties; negative when they overlap. */
    private static Duration gapBetween(Pairing a, Pairing b) {
        return a.getReleaseTime().isAfter(b.getReportTime())
                ? Duration.between(b.getReleaseTime(), a.getReportTime())
                : Duration.between(a.getReleaseTime(), b.getReportTime());
    }
}
