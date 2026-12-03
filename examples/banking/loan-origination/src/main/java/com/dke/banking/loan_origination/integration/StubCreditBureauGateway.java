package com.dke.banking.loan_origination.integration;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Deterministic stand-in for a bureau: fixed reports for the seeded applicants. */
@Component
public class StubCreditBureauGateway implements CreditBureauGateway {

    private static final Map<String, CreditReport> FILES = Map.of(
            "APP-1001", new CreditReport("APP-1001", 762, new BigDecimal("1450.00")),
            "APP-1002", new CreditReport("APP-1002", 701, new BigDecimal("1200.00")),
            "APP-1003", new CreditReport("APP-1003", 645, new BigDecimal("900.00")),
            "APP-1004", new CreditReport("APP-1004", 552, new BigDecimal("400.00")));

    @Override
    public CreditReport pull(String applicantId) {
        return FILES.getOrDefault(applicantId, new CreditReport(applicantId, 620, BigDecimal.ZERO));
    }
}
