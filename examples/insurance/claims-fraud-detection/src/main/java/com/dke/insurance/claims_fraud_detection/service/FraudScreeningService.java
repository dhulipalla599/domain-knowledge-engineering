package com.dke.insurance.claims_fraud_detection.service;

import com.dke.insurance.claims_fraud_detection.domain.FraudEvent;
import com.dke.insurance.claims_fraud_detection.domain.FraudScreening;
import com.dke.insurance.claims_fraud_detection.domain.RuleViolationException;
import com.dke.insurance.claims_fraud_detection.domain.ScreeningStatus;
import com.dke.insurance.claims_fraud_detection.repository.FraudScreeningRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudScreeningService {

    static final int REFERRAL_THRESHOLD = 60;

    private final FraudScreeningRepository screenings;
    private final FraudScorer scorer;
    private final ApplicationEventPublisher events;

    public FraudScreeningService(FraudScreeningRepository screenings, FraudScorer scorer,
                                 ApplicationEventPublisher events) {
        this.screenings = screenings;
        this.scorer = scorer;
        this.events = events;
    }

    public record ScreeningResult(FraudScreening screening, boolean created) {
    }

    /** Screen one version of a claim. The score can clear or refer; it can never deny. */
    @Transactional
    public ScreeningResult screen(ClaimFacts facts) {
        if (facts.lossDate().isAfter(facts.reportedOn())) {
            throw new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY, "LOSS_AFTER_REPORT",
                    "Loss date %s is after the report date %s".formatted(facts.lossDate(), facts.reportedOn()));
        }
        Optional<FraudScreening> existing = screenings.findByClaimNumber(facts.claimNumber());
        if (existing.isPresent()) {
            int latest = existing.get().getClaimVersion();
            if (facts.claimVersion() == latest) {
                return new ScreeningResult(existing.get(), false);   // redelivery: same answer, no new events
            }
            if (facts.claimVersion() < latest) {
                throw new RuleViolationException(HttpStatus.CONFLICT, "STALE_CLAIM_VERSION",
                        "Claim %s was already screened at version %d".formatted(facts.claimNumber(), latest));
            }
        }

        FraudScorer.Assessment assessment = scorer.assess(facts);
        FraudScreening screening = existing.orElseGet(
                () -> new FraudScreening(facts.claimNumber(), facts.claimantId()));
        screening.recordAssessment(facts.claimVersion(), facts.payoutAccountToken(),
                assessment.score(), assessment.indicators());
        events.publishEvent(new FraudEvent.ClaimScreened(facts.claimNumber(), facts.claimVersion(),
                assessment.score(), assessment.indicators()));

        if (screening.needsReferral(REFERRAL_THRESHOLD)) {
            screening.refer();
            events.publishEvent(new FraudEvent.ClaimReferred(facts.claimNumber(), facts.claimVersion(),
                    assessment.score(), assessment.indicators()));
        } else if (screening.getStatus() == ScreeningStatus.SCREENED) {
            screening.clearAutomatically();
        }   // otherwise keep the status: a lower score never closes an open investigation
        return new ScreeningResult(screenings.save(screening), existing.isEmpty());
    }

    @Transactional
    public FraudScreening assign(Long id, String investigatorId) {
        FraudScreening screening = get(id);
        screening.assignTo(investigatorId);
        return screening;
    }

    /** Record the investigator's finding. Confirming fraud needs evidence and a second approver. */
    @Transactional
    public FraudScreening close(Long id, boolean fraud, String investigatorId, String approverId, String evidence) {
        FraudScreening screening = get(id);
        if (fraud) {
            screening.confirmFraud(investigatorId, approverId, evidence);
        } else {
            screening.clearAfterInvestigation(investigatorId, evidence);
        }
        events.publishEvent(new FraudEvent.CaseClosed(screening.getClaimNumber(), screening.getStatus(),
                investigatorId));
        return screening;
    }

    @Transactional(readOnly = true)
    public FraudScreening get(Long id) {
        return screenings.findById(id).orElseThrow(() -> new RuleViolationException(
                HttpStatus.NOT_FOUND, "SCREENING_NOT_FOUND", "No fraud screening with id " + id));
    }

    @Transactional(readOnly = true)
    public List<FraudScreening> byStatus(ScreeningStatus status) {
        return screenings.findByStatusOrderByScoreDescIdAsc(status);
    }
}
