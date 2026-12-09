package com.dke.insurance.first_notice_of_loss_and_claims_processing.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Domain events. Each maps to a Kafka topic in production, keyed by claimId so one claim stays ordered. */
public sealed interface ClaimEvent {

    String topic();

    Long claimId();

    /** Topic: claims.fnol-received */
    record FnolReceived(Long claimId, String policyNumber, String peril, LocalDate lossDate, BigDecimal reserveAmount)
            implements ClaimEvent {
        public String topic() { return "claims.fnol-received"; }
    }

    /** Topic: claims.coverage-denied */
    record CoverageDenied(Long claimId, String reason) implements ClaimEvent {
        public String topic() { return "claims.coverage-denied"; }
    }

    /** Topic: claims.referred-to-siu */
    record ReferredToSiu(Long claimId, int fraudScore, String reason) implements ClaimEvent {
        public String topic() { return "claims.referred-to-siu"; }
    }

    /** Topic: claims.settled */
    record ClaimSettled(Long claimId, BigDecimal payableAmount, String adjusterId) implements ClaimEvent {
        public String topic() { return "claims.settled"; }
    }

    /** Topic: claims.payment-issued */
    record PaymentIssued(Long claimId, BigDecimal amount, String paymentReference) implements ClaimEvent {
        public String topic() { return "claims.payment-issued"; }
    }
}
