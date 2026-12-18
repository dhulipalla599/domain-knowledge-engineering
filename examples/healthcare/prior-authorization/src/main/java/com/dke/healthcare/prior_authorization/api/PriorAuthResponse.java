package com.dke.healthcare.prior_authorization.api;

import com.dke.healthcare.prior_authorization.domain.AuthStatus;
import com.dke.healthcare.prior_authorization.domain.PriorAuthRequest;
import com.dke.healthcare.prior_authorization.domain.Urgency;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PriorAuthResponse(UUID id, String memberId, String providerNpi, String serviceCode,
                                String diagnosisCode, int units, LocalDate serviceDate, Urgency urgency,
                                AuthStatus status, String authorizationNumber, Instant decisionDueAt,
                                Instant decidedAt, String decidedBy, String decisionReason) {

    public static PriorAuthResponse from(PriorAuthRequest r) {
        return new PriorAuthResponse(r.getId(), r.getMemberId(), r.getProviderNpi(), r.getServiceCode(),
                r.getDiagnosisCode(), r.getUnits(), r.getServiceDate(), r.getUrgency(), r.getStatus(),
                r.getAuthorizationNumber(), r.getDecisionDueAt(), r.getDecidedAt(), r.getDecidedBy(),
                r.getDecisionReason());
    }
}
