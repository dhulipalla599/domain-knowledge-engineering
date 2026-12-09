package com.dke.insurance.first_notice_of_loss_and_claims_processing.integration;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/** Deterministic in-memory payment stub: the same claim always gets the same reference. */
@Component
public class StubPaymentGateway implements PaymentGateway {

    @Override
    public String pay(String claimNumber, BigDecimal amount) {
        return "PAY-" + claimNumber;
    }
}
