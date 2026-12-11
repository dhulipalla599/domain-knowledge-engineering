package com.dke.retail.loyalty_program.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

/** A loyalty member and their available points balance. The ledger is the audit trail behind the balance. */
@Entity
public class Member {

    public static final int MIN_REDEMPTION = 500;   // smallest redemption allowed at checkout
    public static final int REDEMPTION_BLOCK = 100; // points are redeemed in blocks of 100 (= 1.00 off)

    @Id
    private String id;
    private String name;
    @Enumerated(EnumType.STRING)
    private Tier tier;
    private int pointsBalance;
    private boolean suspended; // fraud hold: the member can still earn but cannot redeem
    @Version
    private long version;

    protected Member() {
    }

    public Member(String id, String name, Tier tier, int pointsBalance) {
        this.id = id;
        this.name = name;
        this.tier = tier;
        this.pointsBalance = pointsBalance;
    }

    public void credit(int points) {
        if (points < 0) {
            throw new LoyaltyException.InvalidRedemption("Cannot credit a negative number of points: " + points);
        }
        pointsBalance += points;
    }

    /** Places a hold on points for a checkout. The core redemption rules live here. */
    public void reserve(int points) {
        if (suspended) {
            throw new LoyaltyException.MemberSuspended(id);
        }
        if (points < MIN_REDEMPTION || points % REDEMPTION_BLOCK != 0) {
            throw new LoyaltyException.InvalidRedemption("Redemptions must be at least " + MIN_REDEMPTION
                    + " points in blocks of " + REDEMPTION_BLOCK + ", was " + points);
        }
        if (points > pointsBalance) {
            throw new LoyaltyException.InsufficientPoints(id, pointsBalance, points);
        }
        pointsBalance -= points;
    }

    public void suspend() {
        suspended = true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Tier getTier() { return tier; }
    public int getPointsBalance() { return pointsBalance; }
    public boolean isSuspended() { return suspended; }
}
