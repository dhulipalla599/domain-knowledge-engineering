package com.dke.banking.loan_origination.integration;

import com.dke.banking.loan_origination.domain.LoanEvents;
import com.dke.banking.loan_origination.domain.LoanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Stand-in for the Kafka consumers on the page: notifications (adverse action / offer letters),
 * servicing (creates the loan account) and the audit trail.
 */
@Component
public class LoanEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoanEventListener.class);

    @EventListener
    void onSubmitted(LoanEvents.ApplicationSubmitted e) {
        log.info("[loan.application.submitted] {} applicant={} amount={} term={}",
                e.applicationId(), e.applicantId(), e.amount(), e.termMonths());
    }

    @EventListener
    void onDecided(LoanEvents.ApplicationDecided e) {
        if (e.decision() == LoanStatus.DECLINED) {
            log.info("[loan.application.decided] {} DECLINED, queue adverse action notice, reasons={}",
                    e.applicationId(), e.reasons());
        } else {
            log.info("[loan.application.decided] {} {} reasons={}", e.applicationId(), e.decision(), e.reasons());
        }
    }

    @EventListener
    void onAccepted(LoanEvents.OfferAccepted e) {
        log.info("[loan.offer.accepted] {} apr={} -> generate loan agreement", e.applicationId(), e.apr());
    }

    @EventListener
    void onFunded(LoanEvents.LoanFunded e) {
        log.info("[loan.funded] {} ref={} -> open servicing account", e.applicationId(), e.disbursementReference());
    }
}
