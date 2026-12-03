package com.dke.banking.loan_origination.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Domain events. Each record is named after the Kafka topic it would be published to in production. */
public final class LoanEvents {

    private LoanEvents() {
    }

    /** Topic: loan.application.submitted */
    public record ApplicationSubmitted(UUID applicationId, String applicantId, BigDecimal amount, int termMonths,
                                       Instant occurredAt) {
    }

    /** Topic: loan.application.decided */
    public record ApplicationDecided(UUID applicationId, String applicantId, LoanStatus decision, List<String> reasons,
                                     Instant occurredAt) {
    }

    /** Topic: loan.offer.accepted */
    public record OfferAccepted(UUID applicationId, String applicantId, BigDecimal amount, BigDecimal apr,
                                Instant occurredAt) {
    }

    /** Topic: loan.funded */
    public record LoanFunded(UUID applicationId, String applicantId, BigDecimal amount, String disbursementReference,
                             Instant occurredAt) {
    }
}
