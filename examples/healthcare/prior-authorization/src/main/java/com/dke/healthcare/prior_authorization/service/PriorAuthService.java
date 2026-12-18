package com.dke.healthcare.prior_authorization.service;

import com.dke.healthcare.prior_authorization.domain.AuthStatus;
import com.dke.healthcare.prior_authorization.domain.CoveragePolicy;
import com.dke.healthcare.prior_authorization.domain.PriorAuthEvents.PriorAuthDecided;
import com.dke.healthcare.prior_authorization.domain.PriorAuthEvents.PriorAuthSubmitted;
import com.dke.healthcare.prior_authorization.domain.PriorAuthRequest;
import com.dke.healthcare.prior_authorization.domain.RuleViolationException;
import com.dke.healthcare.prior_authorization.domain.Urgency;
import com.dke.healthcare.prior_authorization.integration.EligibilityGateway;
import com.dke.healthcare.prior_authorization.repository.CoveragePolicyRepository;
import com.dke.healthcare.prior_authorization.repository.PriorAuthRequestRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Intake, auto-adjudication and clinical decisions for prior authorization requests. */
@Service
public class PriorAuthService {

    public static final String AUTO_ADJUDICATOR = "auto-adjudication";

    public record SubmitCommand(String idempotencyKey, String memberId, String providerNpi, String serviceCode,
                                String diagnosisCode, int units, LocalDate serviceDate, Urgency urgency) {
    }

    public record SubmitResult(PriorAuthRequest request, boolean created) {
    }

    private final PriorAuthRequestRepository requests;
    private final CoveragePolicyRepository policies;
    private final EligibilityGateway eligibility;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public PriorAuthService(PriorAuthRequestRepository requests, CoveragePolicyRepository policies,
                            EligibilityGateway eligibility, ApplicationEventPublisher events, Clock clock) {
        this.requests = requests;
        this.policies = policies;
        this.eligibility = eligibility;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public SubmitResult submit(SubmitCommand cmd) {
        Optional<PriorAuthRequest> existing = requests.findByIdempotencyKey(cmd.idempotencyKey());
        if (existing.isPresent()) {
            return new SubmitResult(existing.get(), false); // provider retry: same answer, no duplicate case
        }

        CoveragePolicy policy = policies.findById(cmd.serviceCode())
                .orElseThrow(() -> RuleViolationException.unprocessable("UNKNOWN_SERVICE_CODE",
                        "No coverage policy for service code " + cmd.serviceCode()));
        if (!policy.isAuthRequired()) {
            throw RuleViolationException.unprocessable("AUTH_NOT_REQUIRED",
                    "Service " + cmd.serviceCode() + " does not require prior authorization");
        }
        if (!eligibility.isCovered(cmd.memberId(), cmd.serviceDate())) {
            throw RuleViolationException.unprocessable("MEMBER_NOT_ELIGIBLE",
                    "Member " + cmd.memberId() + " has no active coverage on " + cmd.serviceDate());
        }

        Instant now = clock.instant();
        PriorAuthRequest request = PriorAuthRequest.submit(UUID.randomUUID(), cmd.idempotencyKey(),
                cmd.memberId(), cmd.providerNpi(), cmd.serviceCode(), cmd.diagnosisCode(), cmd.units(),
                cmd.serviceDate(), cmd.urgency(), now);

        // Automation may approve; it never denies. Anything outside criteria goes to a clinician.
        if (policy.meetsAutoApprovalCriteria(cmd.diagnosisCode(), cmd.units())) {
            request.approve(AUTO_ADJUDICATOR, "Meets " + policy.getServiceCode() + " criteria", now);
        } else {
            request.pend("Outside auto-approval criteria; clinical review required");
        }
        requests.save(request);

        events.publishEvent(new PriorAuthSubmitted(request.getId(), request.getMemberId(),
                request.getServiceCode(), request.getUrgency(), request.getDecisionDueAt()));
        if (request.getStatus() == AuthStatus.APPROVED) {
            events.publishEvent(PriorAuthDecided.of(request));
        }
        return new SubmitResult(request, true);
    }

    @Transactional
    public PriorAuthRequest decide(UUID id, AuthStatus outcome, String reviewerId, String reason) {
        PriorAuthRequest request = get(id);
        Instant now = clock.instant();
        switch (outcome) {
            case APPROVED -> request.approve(reviewerId, reason, now);
            case DENIED -> request.deny(reviewerId, reason, now);
            default -> throw RuleViolationException.unprocessable("INVALID_OUTCOME",
                    "A reviewer decision must be APPROVED or DENIED");
        }
        events.publishEvent(PriorAuthDecided.of(request));
        return request;
    }

    @Transactional(readOnly = true)
    public PriorAuthRequest get(UUID id) {
        return requests.findById(id).orElseThrow(() -> RuleViolationException.notFound("NOT_FOUND",
                "Prior authorization " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<PriorAuthRequest> queue(AuthStatus status) {
        return requests.findByStatusOrderByDecisionDueAtAsc(status);
    }
}
