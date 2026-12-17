package com.dke.banking.fraud_detection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Immutable record of one real-time decision: what we saw, the score and why. */
@Entity
public class Screening {

    @Id
    private UUID id;
    @Column(unique = true, nullable = false)
    private String transactionId;
    private String customerId;
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;
    private String currency;
    private String merchantName;
    private String mcc;
    private String country;
    private String deviceId;
    private Instant occurredAt;
    private int riskScore;
    @Enumerated(EnumType.STRING)
    private Decision decision;
    private String reasons;
    private Instant screenedAt;

    protected Screening() {
    }

    public static Screening of(TransactionDetails tx, int riskScore, Decision decision, List<String> reasons) {
        var s = new Screening();
        s.id = UUID.randomUUID();
        s.transactionId = tx.transactionId();
        s.customerId = tx.customerId();
        s.amount = tx.amount();
        s.currency = tx.currency();
        s.merchantName = tx.merchantName();
        s.mcc = tx.mcc();
        s.country = tx.country();
        s.deviceId = tx.deviceId();
        s.occurredAt = tx.occurredAt();
        s.riskScore = riskScore;
        s.decision = decision;
        s.reasons = String.join(",", reasons);
        s.screenedAt = Instant.now();
        return s;
    }

    /** A retry must carry the same payment; anything else is a reused id. */
    public boolean sameRequest(TransactionDetails tx) {
        return customerId.equals(tx.customerId())
                && amount.compareTo(tx.amount()) == 0
                && currency.equals(tx.currency());
    }

    public List<String> reasonList() {
        return reasons == null || reasons.isBlank() ? List.of() : Arrays.asList(reasons.split(","));
    }

    public UUID getId() { return id; }
    public String getTransactionId() { return transactionId; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getMerchantName() { return merchantName; }
    public String getCountry() { return country; }
    public int getRiskScore() { return riskScore; }
    public Decision getDecision() { return decision; }
    public Instant getOccurredAt() { return occurredAt; }
}
