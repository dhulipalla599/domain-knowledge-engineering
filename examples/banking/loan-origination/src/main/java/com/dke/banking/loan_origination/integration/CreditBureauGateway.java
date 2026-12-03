package com.dke.banking.loan_origination.integration;

import java.math.BigDecimal;

/** Port to a credit bureau (in production: Experian, Equifax or TransUnion via a vendor API). */
public interface CreditBureauGateway {

    CreditReport pull(String applicantId);

    /** The two facts underwriting needs: a score and the monthly debt obligations on the file. */
    record CreditReport(String applicantId, int score, BigDecimal monthlyDebt) {
    }
}
