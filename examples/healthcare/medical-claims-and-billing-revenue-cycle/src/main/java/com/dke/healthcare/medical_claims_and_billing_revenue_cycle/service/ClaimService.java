package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.service;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api.ClaimDtos.AdjustmentRequest;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api.ClaimDtos.CreateClaimRequest;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api.ClaimDtos.RemittanceRequest;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Claim;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimEvents.ClaimAcknowledged;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimEvents.ClaimSubmitted;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimEvents.RemittancePosted;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimStatus;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Payer;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.integration.ClearinghouseGateway;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.integration.ClearinghouseGateway.Acknowledgement;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.repository.ClaimRepository;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.repository.PayerRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

    private final ClaimRepository claims;
    private final PayerRepository payers;
    private final ClaimScrubber scrubber;
    private final ClearinghouseGateway clearinghouse;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public ClaimService(ClaimRepository claims, PayerRepository payers, ClaimScrubber scrubber,
                        ClearinghouseGateway clearinghouse, ApplicationEventPublisher events, Clock clock) {
        this.claims = claims;
        this.payers = payers;
        this.scrubber = scrubber;
        this.clearinghouse = clearinghouse;
        this.events = events;
        this.clock = clock;
    }

    /** One claim per encounter: a second create for the same encounter is a duplicate bill. */
    @Transactional
    public Claim create(CreateClaimRequest r) {
        claims.findByEncounterId(r.encounterId()).ifPresent(existing -> {
            throw new IllegalStateException("Encounter %s is already billed on claim %s".formatted(r.encounterId(), existing.getId()));
        });
        payer(r.payerId());
        Claim claim = new Claim(r.encounterId(), r.patientName(), r.memberId(), r.payerId(),
                r.billingProviderNpi(), r.serviceDate(), r.diagnosisCodes());
        r.lines().forEach(l -> claim.addLine(l.procedureCode(), l.units(), l.chargeAmount(), l.diagnosisPointer()));
        return claims.save(claim);
    }

    /** Scrub, then send to the clearinghouse and record its acknowledgement. */
    @Transactional
    public Claim submit(String claimId) {
        Claim claim = get(claimId);
        List<String> errors = scrubber.scrub(claim, payer(claim.getPayerId()), LocalDate.now(clock));
        if (!errors.isEmpty()) {
            throw new ClaimRuleException("Claim " + claimId + " failed scrubbing: " + String.join("; ", errors));
        }
        claim.markSubmitted(clock.instant());
        events.publishEvent(new ClaimSubmitted(claim.getId(), claim.getPayerId(), claim.getTotalCharge()));

        Acknowledgement ack = clearinghouse.submit(claim);
        if (ack.accepted()) {
            claim.markAccepted(ack.payerClaimControlNumber());
        } else {
            claim.markRejected(ack.rejectionReason());
        }
        events.publishEvent(new ClaimAcknowledged(claim.getId(), ack.accepted(), ack.payerClaimControlNumber(), ack.rejectionReason()));
        return claim;
    }

    /**
     * Posts an 835 remittance. The payment must balance: charge = paid + all adjustments.
     * Replaying the same trace number is a no-op, so a re-delivered ERA never double-posts.
     */
    @Transactional
    public Claim postRemittance(String claimId, RemittanceRequest r) {
        Claim claim = get(claimId);
        if (r.traceNumber().equals(claim.getRemittanceTrace())) {
            return claim;
        }
        BigDecimal adjusted = r.adjustments().stream().map(AdjustmentRequest::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (r.paidAmount().add(adjusted).compareTo(claim.getTotalCharge()) != 0) {
            throw new ClaimRuleException("Remittance %s does not balance: paid %s + adjustments %s != billed %s"
                    .formatted(r.traceNumber(), r.paidAmount(), adjusted, claim.getTotalCharge()));
        }
        BigDecimal patientShare = r.adjustments().stream()
                .filter(a -> "PR".equals(a.groupCode()))
                .map(AdjustmentRequest::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        claim.applyRemittance(r.traceNumber(), r.paidAmount(), patientShare);
        events.publishEvent(new RemittancePosted(claim.getId(), r.traceNumber(), r.paidAmount(), patientShare));
        return claim;
    }

    @Transactional(readOnly = true)
    public Claim get(String claimId) {
        return claims.findById(claimId).orElseThrow(() -> new NotFoundException("Claim " + claimId + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Claim> byStatus(ClaimStatus status) {
        return claims.findByStatusOrderByServiceDate(status);
    }

    private Payer payer(String payerId) {
        return payers.findById(payerId).orElseThrow(() -> new NotFoundException("Payer " + payerId + " not found"));
    }
}
