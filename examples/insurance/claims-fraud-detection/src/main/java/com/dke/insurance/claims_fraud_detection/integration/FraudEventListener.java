package com.dke.insurance.claims_fraud_detection.integration;

import com.dke.insurance.claims_fraud_detection.domain.FraudEvent;
import com.dke.insurance.claims_fraud_detection.domain.ScreeningStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for the Kafka consumers of the fraud.* topics. */
@Component
public class FraudEventListener {

    private static final Logger log = LoggerFactory.getLogger(FraudEventListener.class);

    private final PaymentHoldGateway payments;

    public FraudEventListener(PaymentHoldGateway payments) {
        this.payments = payments;
    }

    @EventListener
    public void onAnyEvent(FraudEvent event) {
        log.info("{} key={}", event.topic(), event.claimNumber());
    }

    @EventListener
    public void onClaimReferred(FraudEvent.ClaimReferred event) {
        payments.hold(event.claimNumber());
    }

    /** Only a cleared case releases the money; confirmed fraud stays held for the adjuster's decision. */
    @EventListener
    public void onCaseClosed(FraudEvent.CaseClosed event) {
        if (event.outcome() == ScreeningStatus.CLEARED) {
            payments.release(event.claimNumber());
        }
    }
}
