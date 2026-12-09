package com.dke.insurance.first_notice_of_loss_and_claims_processing.integration;

import java.math.BigDecimal;

/** Pays a settled claim. Production: the insurer's disbursement system or bank payment API. */
public interface PaymentGateway {

    /** Returns the payment reference. The claim number doubles as the idempotency key. */
    String pay(String claimNumber, BigDecimal amount);
}
