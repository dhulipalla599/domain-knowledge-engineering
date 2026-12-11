package com.dke.retail.loyalty_program.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;

/** Append-only record of every points movement. Positive points add to the balance, negative points remove. */
@Entity
public class LedgerEntry {

    public enum Type { EARN, REDEEM, RELEASE }

    @Id
    private String id;
    private String memberId;
    @Enumerated(EnumType.STRING)
    private Type type;
    private int points;
    private String orderId;
    @Column(unique = true)
    private String idempotencyKey; // EARN:<orderId>, REDEEM:<redemptionId>, RELEASE:<redemptionId>
    private Instant createdAt;

    protected LedgerEntry() {
    }

    public LedgerEntry(String memberId, Type type, int points, String orderId, String idempotencyKey) {
        this.id = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.type = type;
        this.points = points;
        this.orderId = orderId;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public Type getType() { return type; }
    public int getPoints() { return points; }
    public String getOrderId() { return orderId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Instant getCreatedAt() { return createdAt; }
}
