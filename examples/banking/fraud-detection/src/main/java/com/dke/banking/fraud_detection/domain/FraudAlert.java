package com.dke.banking.fraud_detection.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

/** A case an analyst works: opened by a REVIEW or BLOCK decision, closed with a label. */
@Entity
public class FraudAlert {

    @Id
    private UUID id;
    private UUID screeningId;
    private String transactionId;
    private String customerId;
    private int riskScore;
    @Enumerated(EnumType.STRING)
    private AlertStatus status;
    private String assignedTo;
    private String resolutionNote;
    private Instant createdAt;
    private Instant resolvedAt;
    @Version
    private long version;

    protected FraudAlert() {
    }

    public static FraudAlert open(Screening screening) {
        var a = new FraudAlert();
        a.id = UUID.randomUUID();
        a.screeningId = screening.getId();
        a.transactionId = screening.getTransactionId();
        a.customerId = screening.getCustomerId();
        a.riskScore = screening.getRiskScore();
        a.status = AlertStatus.OPEN;
        a.createdAt = Instant.now();
        return a;
    }

    public void assign(String analyst) {
        moveTo(AlertStatus.UNDER_REVIEW);
        this.assignedTo = analyst;
    }

    public void resolve(AlertStatus outcome, String note) {
        moveTo(outcome);
        this.resolutionNote = note;
        this.resolvedAt = Instant.now();
    }

    private void moveTo(AlertStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Alert " + id + " cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public UUID getId() { return id; }
    public UUID getScreeningId() { return screeningId; }
    public String getTransactionId() { return transactionId; }
    public String getCustomerId() { return customerId; }
    public int getRiskScore() { return riskScore; }
    public AlertStatus getStatus() { return status; }
    public String getAssignedTo() { return assignedTo; }
    public String getResolutionNote() { return resolutionNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
}
