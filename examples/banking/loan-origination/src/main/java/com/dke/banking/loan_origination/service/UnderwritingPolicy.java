package com.dke.banking.loan_origination.service;

import com.dke.banking.loan_origination.domain.LoanStatus;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * The credit policy as pure code: score bands, risk-based pricing and debt-to-income (DTI) limits.
 * Thresholds are illustrative; every lender sets its own in a governed credit policy.
 */
@Component
public class UnderwritingPolicy {

    static final int MIN_SCORE = 580;
    static final int AUTO_APPROVE_SCORE = 680;
    static final BigDecimal AUTO_APPROVE_MAX_DTI = new BigDecimal("0.43");
    static final BigDecimal HARD_MAX_DTI = new BigDecimal("0.50");

    public record Result(LoanStatus outcome, BigDecimal apr, BigDecimal monthlyPayment, BigDecimal debtToIncome,
                         List<String> reasons) {
    }

    public Result evaluate(int creditScore, BigDecimal monthlyDebt, BigDecimal monthlyIncome,
                           BigDecimal amount, int termMonths) {
        if (creditScore < MIN_SCORE) {
            return new Result(LoanStatus.DECLINED, null, null, null, List.of("CREDIT_SCORE_BELOW_MINIMUM"));
        }
        BigDecimal apr = aprFor(creditScore);
        BigDecimal payment = monthlyPayment(amount, apr, termMonths);
        BigDecimal dti = monthlyDebt.add(payment).divide(monthlyIncome, 4, RoundingMode.HALF_UP);

        if (dti.compareTo(HARD_MAX_DTI) > 0) {
            return new Result(LoanStatus.DECLINED, apr, payment, dti, List.of("DEBT_TO_INCOME_TOO_HIGH"));
        }
        List<String> reviewReasons = new ArrayList<>();
        if (creditScore < AUTO_APPROVE_SCORE) {
            reviewReasons.add("SCORE_IN_REVIEW_BAND");
        }
        if (dti.compareTo(AUTO_APPROVE_MAX_DTI) > 0) {
            reviewReasons.add("DTI_IN_REVIEW_BAND");
        }
        LoanStatus outcome = reviewReasons.isEmpty() ? LoanStatus.APPROVED : LoanStatus.REFERRED;
        return new Result(outcome, apr, payment, dti, List.copyOf(reviewReasons));
    }

    /** Risk-based pricing: better score, lower annual percentage rate. */
    static BigDecimal aprFor(int creditScore) {
        if (creditScore >= 740) return new BigDecimal("7.99");
        if (creditScore >= AUTO_APPROVE_SCORE) return new BigDecimal("10.99");
        return new BigDecimal("14.99");
    }

    /** Standard amortizing payment: P * r / (1 - (1 + r)^-n), rounded to cents. */
    static BigDecimal monthlyPayment(BigDecimal principal, BigDecimal aprPercent, int termMonths) {
        MathContext mc = MathContext.DECIMAL64;
        BigDecimal r = aprPercent.divide(BigDecimal.valueOf(1200), mc);
        BigDecimal growth = BigDecimal.ONE.add(r).pow(termMonths, mc);
        BigDecimal factor = r.multiply(growth, mc).divide(growth.subtract(BigDecimal.ONE), mc);
        return principal.multiply(factor, mc).setScale(2, RoundingMode.HALF_UP);
    }
}
