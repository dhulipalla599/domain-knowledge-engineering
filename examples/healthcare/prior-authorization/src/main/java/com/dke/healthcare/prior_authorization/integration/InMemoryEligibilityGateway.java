package com.dke.healthcare.prior_authorization.integration;

import java.time.LocalDate;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Deterministic stand-in: fixed coverage periods for the seeded members. */
@Component
public class InMemoryEligibilityGateway implements EligibilityGateway {

    private record Coverage(LocalDate start, LocalDate end) {
    }

    private static final Map<String, Coverage> COVERAGE = Map.of(
            "M-1001", new Coverage(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 12, 31)),
            "M-1002", new Coverage(LocalDate.of(2025, 7, 1), LocalDate.of(2027, 6, 30)),
            "M-2002", new Coverage(LocalDate.of(2025, 1, 1), LocalDate.of(2026, 6, 30)));

    @Override
    public boolean isCovered(String memberId, LocalDate serviceDate) {
        Coverage c = COVERAGE.get(memberId);
        return c != null && !serviceDate.isBefore(c.start()) && !serviceDate.isAfter(c.end());
    }
}
