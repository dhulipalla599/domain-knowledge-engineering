package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.integration;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimEvents.ClaimAcknowledged;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimEvents.ClaimSubmitted;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimEvents.RemittancePosted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for the Kafka consumers: billing work queue, analytics and patient statements. */
@Component
public class ClaimEventListener {

    private static final Logger log = LoggerFactory.getLogger(ClaimEventListener.class);

    @EventListener
    public void onSubmitted(ClaimSubmitted e) {
        log.info("[rcm.claim-submitted] claim={} payer={} charge={}", e.claimId(), e.payerId(), e.totalCharge());
    }

    @EventListener
    public void onAcknowledged(ClaimAcknowledged e) {
        if (e.accepted()) {
            log.info("[rcm.claim-acknowledged] claim={} accepted as {}", e.claimId(), e.payerClaimControlNumber());
        } else {
            log.warn("[rcm.claim-acknowledged] claim={} rejected: {} -> billing work queue", e.claimId(), e.rejectionReason());
        }
    }

    @EventListener
    public void onRemittancePosted(RemittancePosted e) {
        if (e.patientResponsibility().signum() > 0) {
            log.info("[rcm.remittance-posted] claim={} patient owes {} -> queue patient statement", e.claimId(), e.patientResponsibility());
        } else {
            log.info("[rcm.remittance-posted] claim={} closed with no patient balance", e.claimId());
        }
    }
}
