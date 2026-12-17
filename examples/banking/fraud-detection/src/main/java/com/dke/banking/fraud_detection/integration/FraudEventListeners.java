package com.dke.banking.fraud_detection.integration;

import com.dke.banking.fraud_detection.domain.AlertStatus;
import com.dke.banking.fraud_detection.domain.FraudEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-ins for the Apache Kafka consumers of the fraud topics. */
@Component
public class FraudEventListeners {

    private static final Logger log = LoggerFactory.getLogger(FraudEventListeners.class);
    private final CardControlGateway cardControl;

    public FraudEventListeners(CardControlGateway cardControl) {
        this.cardControl = cardControl;
    }

    /** fraud.transaction.scored: analytics and model monitoring would consume this. */
    @EventListener
    public void onScored(FraudEvent.TransactionScored e) {
        log.info("[{}] {} score={} decision={} reasons={}", FraudEvent.TransactionScored.TOPIC,
                e.transactionId(), e.riskScore(), e.decision(), e.reasons());
    }

    /** fraud.alert.raised: the case-management queue and customer "was this you?" messaging. */
    @EventListener
    public void onAlertRaised(FraudEvent.AlertRaised e) {
        log.info("[{}] alert {} queued for transaction {}", FraudEvent.AlertRaised.TOPIC,
                e.alertId(), e.transactionId());
    }

    /** fraud.alert.resolved: block the card on confirmed fraud; labels also feed model retraining. */
    @EventListener
    public void onAlertResolved(FraudEvent.AlertResolved e) {
        log.info("[{}] alert {} resolved as {} by {}", FraudEvent.AlertResolved.TOPIC,
                e.alertId(), e.outcome(), e.analyst());
        if (e.outcome() == AlertStatus.CONFIRMED_FRAUD) {
            cardControl.blockCard(e.customerId(), "Confirmed fraud on " + e.transactionId());
        }
    }
}
