package com.dke.insurance.first_notice_of_loss_and_claims_processing.service;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Claim;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.ClaimEvent;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.ClaimStatus;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Policy;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.integration.FraudScoringClient;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.repository.ClaimRepository;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.repository.PolicyRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

    static final int SIU_THRESHOLD = 70;
    static final int LATE_NOTICE_DAYS = 30;
    private static final List<ClaimStatus> NOT_OPEN = List.of(ClaimStatus.DENIED, ClaimStatus.CLOSED);

    private final ClaimRepository claims;
    private final PolicyRepository policies;
    private final FraudScoringClient fraudScoring;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public ClaimService(ClaimRepository claims, PolicyRepository policies, FraudScoringClient fraudScoring,
                        ApplicationEventPublisher events, Clock clock) {
        this.claims = claims;
        this.policies = policies;
        this.fraudScoring = fraudScoring;
        this.events = events;
        this.clock = clock;
    }

    public record ReportResult(Claim claim, boolean created) {
    }

    /** First Notice of Loss: record every notice, then verify coverage and triage it. */
    @Transactional
    public ReportResult reportLoss(String idempotencyKey, String policyNumber, LocalDate lossDate,
                                   String peril, String description, BigDecimal estimatedLoss) {
        var replay = claims.findByIdempotencyKey(idempotencyKey);
        if (replay.isPresent()) {
            return new ReportResult(replay.get(), false);
        }
        Policy policy = policies.findById(policyNumber).orElseThrow(() ->
                new RuleViolationException(HttpStatus.NOT_FOUND, "Unknown policy " + policyNumber));
        if (claims.existsByPolicyNumberAndLossDateAndPerilAndStatusNotIn(policyNumber, lossDate, peril, NOT_OPEN)) {
            throw new RuleViolationException(HttpStatus.CONFLICT,
                    "An open claim already exists for policy %s, %s on %s".formatted(policyNumber, peril, lossDate));
        }

        LocalDate today = LocalDate.now(clock);
        Claim claim = claims.save(new Claim(idempotencyKey, policyNumber, lossDate, today, peril,
                description, estimatedLoss.min(policy.getCoverageLimit())));
        events.publishEvent(new ClaimEvent.FnolReceived(claim.getId(), policyNumber, peril, lossDate,
                claim.getReserveAmount()));

        if (!policy.isInForceOn(lossDate) || !policy.coversPeril(peril)) {
            String reason = policy.isInForceOn(lossDate)
                    ? "Peril " + peril + " is not covered by the policy"
                    : "Loss date is outside the policy period";
            claim.moveTo(ClaimStatus.DENIED, reason);
            events.publishEvent(new ClaimEvent.CoverageDenied(claim.getId(), reason));
            return new ReportResult(claim, true);
        }
        claim.moveTo(ClaimStatus.COVERAGE_CONFIRMED, "Policy in force and peril covered");

        int score = fraudScoring.score(policy, claim);
        claim.recordFraudScore(score);
        boolean lateNotice = ChronoUnit.DAYS.between(lossDate, today) > LATE_NOTICE_DAYS;
        if (score >= SIU_THRESHOLD || lateNotice) {
            String reason = lateNotice ? "Late notice of loss" : "Fraud score " + score;
            claim.moveTo(ClaimStatus.REFERRED_TO_SIU, reason);
            events.publishEvent(new ClaimEvent.ReferredToSiu(claim.getId(), score, reason));
        }
        return new ReportResult(claim, true);
    }

    /** Adjuster agrees the loss amount; the payable amount applies the deductible and limit. */
    @Transactional
    public Claim settle(Long claimId, String adjusterId, BigDecimal assessedLoss) {
        Claim claim = get(claimId);
        Policy policy = policies.findById(claim.getPolicyNumber()).orElseThrow();
        BigDecimal payable = policy.payableFor(assessedLoss);
        if (payable.signum() == 0) {
            throw new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Assessed loss %s does not exceed the deductible %s".formatted(assessedLoss, policy.getDeductible()));
        }
        claim.moveTo(ClaimStatus.APPROVED, "Settled by " + adjusterId);
        events.publishEvent(new ClaimEvent.ClaimSettled(claim.getId(), payable, adjusterId));
        return claim;
    }

    @Transactional
    public void recordPayment(Long claimId, BigDecimal amount, String reference) {
        Claim claim = get(claimId);
        claim.recordPayment(amount, reference);
        events.publishEvent(new ClaimEvent.PaymentIssued(claimId, amount, reference));
    }

    @Transactional(readOnly = true)
    public Claim get(Long claimId) {
        return claims.findById(claimId).orElseThrow(() ->
                new RuleViolationException(HttpStatus.NOT_FOUND, "Unknown claim " + claimId));
    }

    @Transactional(readOnly = true)
    public List<Claim> byStatus(ClaimStatus status) {
        return claims.findByStatusOrderByIdAsc(status);
    }
}
