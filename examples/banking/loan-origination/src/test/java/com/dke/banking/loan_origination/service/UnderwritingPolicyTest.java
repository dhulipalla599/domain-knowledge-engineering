package com.dke.banking.loan_origination.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.dke.banking.loan_origination.domain.LoanStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class UnderwritingPolicyTest {

    private final UnderwritingPolicy policy = new UnderwritingPolicy();

    @Test
    void amortizedPaymentIsRoundedToCents() {
        assertThat(UnderwritingPolicy.monthlyPayment(new BigDecimal("15000.00"), new BigDecimal("10.99"), 48))
                .isEqualByComparingTo("387.61");
    }

    @Test
    void goodScoreAndLowDtiIsApprovedWithRiskBasedPrice() {
        var result = policy.evaluate(701, new BigDecimal("1200.00"), new BigDecimal("5200.00"),
                new BigDecimal("15000.00"), 48);
        assertThat(result.outcome()).isEqualTo(LoanStatus.APPROVED);
        assertThat(result.apr()).isEqualByComparingTo("10.99");
        assertThat(result.debtToIncome()).isEqualByComparingTo("0.3053");
        assertThat(result.reasons()).isEmpty();
    }

    @Test
    void scoreBelowMinimumIsDeclinedWithAdverseActionReason() {
        var result = policy.evaluate(552, new BigDecimal("400.00"), new BigDecimal("3600.00"),
                new BigDecimal("5000.00"), 36);
        assertThat(result.outcome()).isEqualTo(LoanStatus.DECLINED);
        assertThat(result.reasons()).containsExactly("CREDIT_SCORE_BELOW_MINIMUM");
    }

    @Test
    void dtiAboveHardLimitIsDeclinedEvenWithExcellentScore() {
        var result = policy.evaluate(790, new BigDecimal("2500.00"), new BigDecimal("5000.00"),
                new BigDecimal("20000.00"), 36);
        assertThat(result.outcome()).isEqualTo(LoanStatus.DECLINED);
        assertThat(result.reasons()).containsExactly("DEBT_TO_INCOME_TOO_HIGH");
    }

    @Test
    void reviewBandScoreIsReferredToAnUnderwriter() {
        var result = policy.evaluate(645, new BigDecimal("900.00"), new BigDecimal("4100.00"),
                new BigDecimal("8000.00"), 36);
        assertThat(result.outcome()).isEqualTo(LoanStatus.REFERRED);
        assertThat(result.reasons()).containsExactly("SCORE_IN_REVIEW_BAND");
    }
}
