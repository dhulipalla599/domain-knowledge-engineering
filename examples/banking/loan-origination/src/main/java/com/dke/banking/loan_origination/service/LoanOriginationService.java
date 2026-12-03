package com.dke.banking.loan_origination.service;

import com.dke.banking.loan_origination.domain.Applicant;
import com.dke.banking.loan_origination.domain.BusinessRuleException;
import com.dke.banking.loan_origination.domain.BusinessRuleException.Code;
import com.dke.banking.loan_origination.domain.LoanApplication;
import com.dke.banking.loan_origination.domain.LoanEvents;
import com.dke.banking.loan_origination.domain.LoanStatus;
import com.dke.banking.loan_origination.integration.CreditBureauGateway;
import com.dke.banking.loan_origination.integration.CreditBureauGateway.CreditReport;
import com.dke.banking.loan_origination.integration.DisbursementGateway;
import com.dke.banking.loan_origination.repository.ApplicantRepository;
import com.dke.banking.loan_origination.repository.LoanApplicationRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanOriginationService {

    static final Duration OFFER_VALIDITY = Duration.ofDays(30);

    private final LoanApplicationRepository applications;
    private final ApplicantRepository applicants;
    private final CreditBureauGateway creditBureau;
    private final DisbursementGateway disbursement;
    private final UnderwritingPolicy policy;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public LoanOriginationService(LoanApplicationRepository applications, ApplicantRepository applicants,
                                  CreditBureauGateway creditBureau, DisbursementGateway disbursement,
                                  UnderwritingPolicy policy, ApplicationEventPublisher events, Clock clock) {
        this.applications = applications;
        this.applicants = applicants;
        this.creditBureau = creditBureau;
        this.disbursement = disbursement;
        this.policy = policy;
        this.events = events;
        this.clock = clock;
    }

    /** Submit and auto-decision an application. Replaying the same Idempotency-Key returns the original. */
    @Transactional
    public LoanApplication submit(String idempotencyKey, String applicantId, BigDecimal amount, int termMonths,
                                  boolean creditCheckConsent) {
        Optional<LoanApplication> replay = applications.findByIdempotencyKey(idempotencyKey);
        if (replay.isPresent()) {
            return replay.get();
        }
        if (!creditCheckConsent) {
            throw new BusinessRuleException(Code.CONSENT_REQUIRED,
                    "Applicant consent is required before a credit report can be pulled");
        }
        Applicant applicant = applicants.findById(applicantId)
                .orElseThrow(() -> new BusinessRuleException(Code.NOT_FOUND, "Unknown applicant " + applicantId));
        if (applications.existsByApplicantIdAndStatusIn(applicantId, LoanStatus.OPEN)) {
            throw new BusinessRuleException(Code.DUPLICATE_APPLICATION,
                    "Applicant " + applicantId + " already has an open loan application");
        }

        Instant now = clock.instant();
        LoanApplication application = applications.save(
                new LoanApplication(idempotencyKey, applicantId, amount, termMonths, now));
        events.publishEvent(new LoanEvents.ApplicationSubmitted(
                application.getId(), applicantId, amount, termMonths, now));

        CreditReport report = creditBureau.pull(applicantId);
        UnderwritingPolicy.Result result = policy.evaluate(
                report.score(), report.monthlyDebt(), applicant.getMonthlyIncome(), amount, termMonths);
        application.recordDecision(result.outcome(), result.apr(), result.monthlyPayment(), result.debtToIncome(),
                result.reasons(), now, now.plus(OFFER_VALIDITY));
        events.publishEvent(new LoanEvents.ApplicationDecided(
                application.getId(), applicantId, result.outcome(), result.reasons(), now));
        return application;
    }

    @Transactional
    public LoanApplication resolveReferral(UUID id, boolean approve, String note) {
        LoanApplication application = get(id);
        Instant now = clock.instant();
        application.resolveReferral(approve, note, now, now.plus(OFFER_VALIDITY));
        events.publishEvent(new LoanEvents.ApplicationDecided(
                id, application.getApplicantId(), application.getStatus(), application.getReasons(), now));
        return application;
    }

    @Transactional
    public LoanApplication acceptOffer(UUID id) {
        LoanApplication application = get(id);
        Instant now = clock.instant();
        application.acceptOffer(now);
        events.publishEvent(new LoanEvents.OfferAccepted(
                id, application.getApplicantId(), application.getAmount(), application.getApr(), now));
        return application;
    }

    @Transactional
    public LoanApplication fund(UUID id) {
        LoanApplication application = get(id);
        if (application.getStatus() != LoanStatus.ACCEPTED) {
            throw new BusinessRuleException(Code.ILLEGAL_STATE,
                    "Only ACCEPTED applications can be funded; current status is " + application.getStatus());
        }
        String reference = disbursement.disburse(id, application.getApplicantId(), application.getAmount());
        application.markFunded(reference);
        events.publishEvent(new LoanEvents.LoanFunded(
                id, application.getApplicantId(), application.getAmount(), reference, clock.instant()));
        return application;
    }

    @Transactional(readOnly = true)
    public LoanApplication get(UUID id) {
        return applications.findById(id)
                .orElseThrow(() -> new BusinessRuleException(Code.NOT_FOUND, "Unknown application " + id));
    }

    @Transactional(readOnly = true)
    public List<LoanApplication> forApplicant(String applicantId) {
        return applications.findByApplicantIdOrderBySubmittedAtDesc(applicantId);
    }
}
