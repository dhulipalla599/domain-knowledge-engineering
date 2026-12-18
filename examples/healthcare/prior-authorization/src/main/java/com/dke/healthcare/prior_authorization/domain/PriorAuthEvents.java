package com.dke.healthcare.prior_authorization.domain;

import java.time.Instant;
import java.util.UUID;

/** Domain events. Each record stands in for the Apache Kafka topic named in its constant. */
public final class PriorAuthEvents {

    public static final String SUBMITTED_TOPIC = "prior-auth.submitted";
    public static final String DECIDED_TOPIC = "prior-auth.decided";

    private PriorAuthEvents() {
    }

    public record PriorAuthSubmitted(UUID requestId, String memberId, String serviceCode,
                                     Urgency urgency, Instant decisionDueAt) {
    }

    public record PriorAuthDecided(UUID requestId, String memberId, String providerNpi, AuthStatus status,
                                   String authorizationNumber, String decidedBy, boolean decidedLate,
                                   Instant decidedAt) {

        public static PriorAuthDecided of(PriorAuthRequest r) {
            return new PriorAuthDecided(r.getId(), r.getMemberId(), r.getProviderNpi(), r.getStatus(),
                    r.getAuthorizationNumber(), r.getDecidedBy(), r.decidedLate(), r.getDecidedAt());
        }
    }
}
