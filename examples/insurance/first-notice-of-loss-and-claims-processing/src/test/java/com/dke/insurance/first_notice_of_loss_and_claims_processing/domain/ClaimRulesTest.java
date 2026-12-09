package com.dke.insurance.first_notice_of_loss_and_claims_processing.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ClaimRulesTest {

    private final Policy policy = new Policy("HO-1", "Test Holder", LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31), "FIRE, STORM,THEFT", new BigDecimal("50000.00"), new BigDecimal("1000.00"));

    @Test
    void coverageFollowsTheLossDateInclusive() {
        assertThat(policy.isInForceOn(LocalDate.of(2026, 1, 1))).isTrue();
        assertThat(policy.isInForceOn(LocalDate.of(2026, 12, 31))).isTrue();
        assertThat(policy.isInForceOn(LocalDate.of(2025, 12, 31))).isFalse();
        assertThat(policy.isInForceOn(LocalDate.of(2027, 1, 1))).isFalse();
    }

    @Test
    void perilMustBeListedOnThePolicy() {
        assertThat(policy.coversPeril("storm")).isTrue();
        assertThat(policy.coversPeril("FLOOD")).isFalse();
    }

    @Test
    void payableAppliesDeductibleThenLimit() {
        assertThat(policy.payableFor(new BigDecimal("12000.00"))).isEqualByComparingTo("11000.00");
        assertThat(policy.payableFor(new BigDecimal("800.00"))).isEqualByComparingTo("0");
        assertThat(policy.payableFor(new BigDecimal("90000.00"))).isEqualByComparingTo("50000.00");
    }

    @Test
    void lifecycleRejectsIllegalTransitions() {
        Claim claim = new Claim("k", "HO-1", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 2),
                "FIRE", "Kitchen fire", new BigDecimal("5000.00"));
        assertThatThrownBy(() -> claim.moveTo(ClaimStatus.APPROVED, "skip coverage"))
                .isInstanceOf(IllegalStateException.class);
        claim.moveTo(ClaimStatus.COVERAGE_CONFIRMED, "ok");
        claim.moveTo(ClaimStatus.APPROVED, "settled");
        claim.recordPayment(new BigDecimal("4000.00"), "PAY-1");
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.PAID);
        assertThat(claim.getReserveAmount()).isEqualByComparingTo("0");
        assertThatThrownBy(() -> claim.moveTo(ClaimStatus.APPROVED, "again"))
                .isInstanceOf(IllegalStateException.class);
    }
}
