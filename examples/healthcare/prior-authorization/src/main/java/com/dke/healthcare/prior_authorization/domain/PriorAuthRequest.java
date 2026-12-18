package com.dke.healthcare.prior_authorization.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** One provider request to the payer for approval of a service before it is delivered. */
@Entity
@Table(name = "prior_auth_request")
public class PriorAuthRequest {

    @Id
    private UUID id;
    @Column(nullable = false, unique = true)
    private String idempotencyKey;
    @Column(nullable = false)
    private String memberId;
    @Column(nullable = false)
    private String providerNpi;
    @Column(nullable = false)
    private String serviceCode;
    @Column(nullable = false)
    private String diagnosisCode;
    private int units;
    @Column(nullable = false)
    private LocalDate serviceDate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Urgency urgency;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthStatus status;
    @Column(nullable = false)
    private Instant submittedAt;
    @Column(nullable = false)
    private Instant decisionDueAt;
    private Instant decidedAt;
    private String decidedBy;
    private String decisionReason;
    private String authorizationNumber;
    @Version
    private long version;

    protected PriorAuthRequest() {
    }

    public static PriorAuthRequest submit(UUID id, String idempotencyKey, String memberId, String providerNpi,
                                          String serviceCode, String diagnosisCode, int units,
                                          LocalDate serviceDate, Urgency urgency, Instant now) {
        PriorAuthRequest r = new PriorAuthRequest();
        r.id = id;
        r.idempotencyKey = idempotencyKey;
        r.memberId = memberId;
        r.providerNpi = providerNpi;
        r.serviceCode = serviceCode;
        r.diagnosisCode = diagnosisCode;
        r.units = units;
        r.serviceDate = serviceDate;
        r.urgency = urgency;
        r.status = AuthStatus.SUBMITTED;
        r.submittedAt = now;
        r.decisionDueAt = now.plus(urgency.decisionWindow());
        return r;
    }

    public void approve(String decidedBy, String reason, Instant at) {
        transitionTo(AuthStatus.APPROVED);
        this.authorizationNumber = "AUTH-" + id.toString().substring(0, 8).toUpperCase();
        record(decidedBy, reason, at);
    }

    public void pend(String reason) {
        transitionTo(AuthStatus.PENDED);
        this.decisionReason = reason;
    }

    /** Adverse determinations need a named reviewer and a reason the provider can act on (or appeal). */
    public void deny(String reviewerId, String reason, Instant at) {
        if (reviewerId == null || reviewerId.isBlank() || reason == null || reason.isBlank()) {
            throw RuleViolationException.unprocessable("DENIAL_REASON_REQUIRED",
                    "A denial must name the clinical reviewer and give a specific reason");
        }
        transitionTo(AuthStatus.DENIED);
        record(reviewerId, reason, at);
    }

    public boolean decidedLate() {
        return decidedAt != null && decidedAt.isAfter(decisionDueAt);
    }

    private void transitionTo(AuthStatus next) {
        if (!status.canTransitionTo(next)) {
            throw RuleViolationException.conflict("ILLEGAL_TRANSITION",
                    "Cannot move prior authorization from " + status + " to " + next);
        }
        this.status = next;
    }

    private void record(String by, String reason, Instant at) {
        this.decidedBy = by;
        this.decisionReason = reason;
        this.decidedAt = at;
    }

    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getMemberId() { return memberId; }
    public String getProviderNpi() { return providerNpi; }
    public String getServiceCode() { return serviceCode; }
    public String getDiagnosisCode() { return diagnosisCode; }
    public int getUnits() { return units; }
    public LocalDate getServiceDate() { return serviceDate; }
    public Urgency getUrgency() { return urgency; }
    public AuthStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getDecisionDueAt() { return decisionDueAt; }
    public Instant getDecidedAt() { return decidedAt; }
    public String getDecidedBy() { return decidedBy; }
    public String getDecisionReason() { return decisionReason; }
    public String getAuthorizationNumber() { return authorizationNumber; }
}
