package com.dke.banking.fraud_detection.service;

import com.dke.banking.fraud_detection.domain.Decision;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RiskPolicyTest {

    private final RiskPolicy policy = new RiskPolicy();
    private static final BigDecimal AVG = new BigDecimal("85.00");

    @Test
    void everydayPaymentIsAllowed() {
        var a = policy.assess(new RiskPolicy.Signals(new BigDecimal("42.50"), AVG, false, 0, false, false, 5));
        assertThat(a.decision()).isEqualTo(Decision.ALLOW);
        assertThat(a.score()).isEqualTo(5);
        assertThat(a.reasons()).isEmpty();
    }

    @Test
    void amountSpikeAloneGoesToReview() {
        var a = policy.assess(new RiskPolicy.Signals(new BigDecimal("600.00"), AVG, false, 0, false, false, 5));
        assertThat(a.decision()).isEqualTo(Decision.REVIEW);
        assertThat(a.score()).isEqualTo(40);
        assertThat(a.reasons()).containsExactly("AMOUNT_SPIKE");
    }

    @Test
    void spikeAbroadOnNewDeviceIsBlocked() {
        var a = policy.assess(new RiskPolicy.Signals(new BigDecimal("1250.00"), AVG, true, 0, true, false, 5));
        assertThat(a.decision()).isEqualTo(Decision.BLOCK);
        assertThat(a.score()).isEqualTo(80);
        assertThat(a.reasons()).containsExactly("AMOUNT_SPIKE", "FOREIGN_COUNTRY", "NEW_DEVICE");
    }

    @Test
    void velocityCountsFromTheLimit() {
        var below = policy.assess(new RiskPolicy.Signals(BigDecimal.TEN, AVG, false, 2, false, false, 5));
        var at = policy.assess(new RiskPolicy.Signals(BigDecimal.TEN, AVG, false, 3, false, false, 5));
        assertThat(below.reasons()).doesNotContain("HIGH_VELOCITY");
        assertThat(at.reasons()).contains("HIGH_VELOCITY");
    }

    @Test
    void blockedCardIsAlwaysBlockedWhateverTheScore() {
        var a = policy.assess(new RiskPolicy.Signals(BigDecimal.ONE, AVG, false, 0, false, true, 0));
        assertThat(a.decision()).isEqualTo(Decision.BLOCK);
        assertThat(a.reasons()).containsExactly("CARD_BLOCKED");
    }

    @Test
    void scoreIsCappedAt100() {
        var a = policy.assess(new RiskPolicy.Signals(new BigDecimal("5000"), AVG, true, 5, true, false, 20));
        assertThat(a.score()).isEqualTo(100);
    }
}
