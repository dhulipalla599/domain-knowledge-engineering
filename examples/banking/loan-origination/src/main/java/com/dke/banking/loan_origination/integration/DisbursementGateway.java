package com.dke.banking.loan_origination.integration;

import java.math.BigDecimal;
import java.util.UUID;

/** Port to core banking: books the loan and credits the customer's deposit account. */
public interface DisbursementGateway {

    /** Must be idempotent per applicationId: calling twice never pays out twice. Returns the booking reference. */
    String disburse(UUID applicationId, String applicantId, BigDecimal amount);
}
