package com.dke.retail.loyalty_program.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Points applied as a discount to one order. One redemption per order. */
@Entity
public class Redemption {

    public static final int POINTS_PER_CURRENCY_UNIT = 100; // 100 points = 1.00 off

    @Id
    private String id;
    private String memberId;
    @Column(unique = true)
    private String orderId;
    private int points;
    @Enumerated(EnumType.STRING)
    private RedemptionStatus status;
    private Instant createdAt;

    protected Redemption() {
    }

    public Redemption(String memberId, String orderId, int points) {
        this.id = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.orderId = orderId;
        this.points = points;
        this.status = RedemptionStatus.RESERVED;
        this.createdAt = Instant.now();
    }

    public void confirm() {
        moveTo(RedemptionStatus.CONFIRMED);
    }

    public void release() {
        moveTo(RedemptionStatus.RELEASED);
    }

    private void moveTo(RedemptionStatus next) {
        if (!status.canMoveTo(next)) {
            throw new LoyaltyException.InvalidTransition(id, status, next);
        }
        status = next;
    }

    public BigDecimal discountValue() {
        return BigDecimal.valueOf(points).movePointLeft(2);
    }

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public String getOrderId() { return orderId; }
    public int getPoints() { return points; }
    public RedemptionStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
