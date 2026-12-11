package com.dke.retail.loyalty_program.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MemberRulesTest {

    @Test
    void earnRoundsDownToWholeUnitsThenAppliesTierRate() {
        assertThat(Tier.BASE.pointsFor(new BigDecimal("84.99"))).isEqualTo(84);
        assertThat(Tier.SILVER.pointsFor(new BigDecimal("84.99"))).isEqualTo(105);
        assertThat(Tier.GOLD.pointsFor(new BigDecimal("84.99"))).isEqualTo(126);
        assertThat(Tier.GOLD.pointsFor(new BigDecimal("0.99"))).isZero();
    }

    @Test
    void reserveDeductsWhenAllRulesPass() {
        var member = new Member("M-1", "Test", Tier.GOLD, 2400);
        member.reserve(1500);
        assertThat(member.getPointsBalance()).isEqualTo(900);
    }

    @Test
    void reserveRejectsBelowMinimumOrPartialBlock() {
        var member = new Member("M-1", "Test", Tier.GOLD, 2400);
        assertThatThrownBy(() -> member.reserve(400)).isInstanceOf(LoyaltyException.InvalidRedemption.class);
        assertThatThrownBy(() -> member.reserve(550)).isInstanceOf(LoyaltyException.InvalidRedemption.class);
        assertThat(member.getPointsBalance()).isEqualTo(2400);
    }

    @Test
    void reserveRejectsMoreThanBalanceAndSuspendedMembers() {
        var member = new Member("M-1", "Test", Tier.BASE, 900);
        assertThatThrownBy(() -> member.reserve(1000))
                .isInstanceOf(LoyaltyException.InsufficientPoints.class)
                .hasMessage("Member M-1 has 900 points, cannot redeem 1000");
        member.suspend();
        assertThatThrownBy(() -> member.reserve(500)).isInstanceOf(LoyaltyException.MemberSuspended.class);
        assertThat(member.getPointsBalance()).isEqualTo(900);
    }

    @Test
    void redemptionCanOnlyLeaveReservedOnce() {
        var redemption = new Redemption("M-1", "ORD-1", 500);
        redemption.confirm();
        assertThat(redemption.getStatus()).isEqualTo(RedemptionStatus.CONFIRMED);
        assertThatThrownBy(redemption::release).isInstanceOf(LoyaltyException.InvalidTransition.class);
        assertThat(redemption.discountValue()).isEqualByComparingTo("5.00");
    }
}
