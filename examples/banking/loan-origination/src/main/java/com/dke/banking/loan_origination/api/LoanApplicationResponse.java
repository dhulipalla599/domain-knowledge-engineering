package com.dke.banking.loan_origination.api;

import com.dke.banking.loan_origination.domain.LoanApplication;
import com.dke.banking.loan_origination.domain.LoanStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LoanApplicationResponse(UUID id, String applicantId, BigDecimal amount, int termMonths,
                                      LoanStatus status, BigDecimal apr, BigDecimal monthlyPayment,
                                      BigDecimal debtToIncome, List<String> reasons, Instant offerExpiresAt,
                                      String disbursementReference) {

    static LoanApplicationResponse from(LoanApplication a) {
        return new LoanApplicationResponse(a.getId(), a.getApplicantId(), a.getAmount(), a.getTermMonths(),
                a.getStatus(), a.getApr(), a.getMonthlyPayment(), a.getDebtToIncome(), a.getReasons(),
                a.getOfferExpiresAt(), a.getDisbursementReference());
    }
}
