package com.dke.banking.fraud_detection.service;

import com.dke.banking.fraud_detection.domain.AlertStatus;
import com.dke.banking.fraud_detection.domain.CustomerProfile;
import com.dke.banking.fraud_detection.domain.Decision;
import com.dke.banking.fraud_detection.domain.FraudAlert;
import com.dke.banking.fraud_detection.domain.FraudEvent;
import com.dke.banking.fraud_detection.domain.Screening;
import com.dke.banking.fraud_detection.domain.TransactionDetails;
import com.dke.banking.fraud_detection.integration.RiskModel;
import com.dke.banking.fraud_detection.repository.CustomerProfileRepository;
import com.dke.banking.fraud_detection.repository.FraudAlertRepository;
import com.dke.banking.fraud_detection.repository.ScreeningRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class FraudDetectionService {

    static final Duration VELOCITY_WINDOW = Duration.ofMinutes(10);
    private static final Set<AlertStatus> OUTCOMES = Set.of(AlertStatus.CONFIRMED_FRAUD, AlertStatus.FALSE_POSITIVE);

    private final CustomerProfileRepository profiles;
    private final ScreeningRepository screenings;
    private final FraudAlertRepository alerts;
    private final RiskModel riskModel;
    private final RiskPolicy policy;
    private final ApplicationEventPublisher events;

    public FraudDetectionService(CustomerProfileRepository profiles, ScreeningRepository screenings,
                                 FraudAlertRepository alerts, RiskModel riskModel, RiskPolicy policy,
                                 ApplicationEventPublisher events) {
        this.profiles = profiles;
        this.screenings = screenings;
        this.alerts = alerts;
        this.riskModel = riskModel;
        this.policy = policy;
        this.events = events;
    }

    /** Score one payment and decide ALLOW / REVIEW / BLOCK. Safe to retry with the same transactionId. */
    @Transactional
    public Screening screen(TransactionDetails tx) {
        var existing = screenings.findByTransactionId(tx.transactionId());
        if (existing.isPresent()) {
            if (!existing.get().sameRequest(tx)) {
                throw new FraudRuleException(HttpStatus.CONFLICT,
                        "Transaction " + tx.transactionId() + " was already screened with different details");
            }
            return existing.get(); // retry: same answer, no second alert, no second event
        }
        CustomerProfile profile = findProfile(tx.customerId());

        long recent = screenings.countByCustomerIdAndOccurredAtBetween(
                tx.customerId(), tx.occurredAt().minus(VELOCITY_WINDOW), tx.occurredAt());
        var signals = new RiskPolicy.Signals(tx.amount(), profile.getAverageAmount(),
                profile.isForeign(tx.country()), recent, profile.isNewDevice(tx.deviceId()),
                profile.isCardBlocked(), riskModel.score(tx));
        var assessment = policy.assess(signals);

        Screening screening = screenings.save(
                Screening.of(tx, assessment.score(), assessment.decision(), assessment.reasons()));
        events.publishEvent(new FraudEvent.TransactionScored(tx.transactionId(), tx.customerId(),
                assessment.score(), assessment.decision(), assessment.reasons()));

        if (assessment.decision() != Decision.ALLOW) {
            FraudAlert alert = alerts.save(FraudAlert.open(screening));
            events.publishEvent(new FraudEvent.AlertRaised(alert.getId(), tx.transactionId(),
                    tx.customerId(), assessment.score()));
        }
        return screening;
    }

    @Transactional
    public FraudAlert assign(UUID alertId, String analyst) {
        FraudAlert alert = findAlert(alertId);
        alert.assign(analyst);
        return alert;
    }

    /** Close a case. Only the assigned analyst may label it; a confirmed fraud blocks the card. */
    @Transactional
    public FraudAlert resolve(UUID alertId, AlertStatus outcome, String analyst, String note) {
        if (!OUTCOMES.contains(outcome)) {
            throw new FraudRuleException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Outcome must be CONFIRMED_FRAUD or FALSE_POSITIVE, not " + outcome);
        }
        FraudAlert alert = findAlert(alertId);
        if (alert.getStatus() == AlertStatus.UNDER_REVIEW && !analyst.equals(alert.getAssignedTo())) {
            throw new FraudRuleException(HttpStatus.FORBIDDEN,
                    "Alert " + alertId + " is assigned to " + alert.getAssignedTo() + ", not " + analyst);
        }
        alert.resolve(outcome, note);
        if (outcome == AlertStatus.CONFIRMED_FRAUD) {
            findProfile(alert.getCustomerId()).blockCard();
        }
        events.publishEvent(new FraudEvent.AlertResolved(alert.getId(), alert.getTransactionId(),
                alert.getCustomerId(), outcome, analyst));
        return alert;
    }

    @Transactional(readOnly = true)
    public List<FraudAlert> alerts(AlertStatus status) {
        return alerts.findByStatusOrderByRiskScoreDesc(status);
    }

    @Transactional(readOnly = true)
    public Screening findScreening(String transactionId) {
        return screenings.findByTransactionId(transactionId).orElseThrow(() ->
                new FraudRuleException(HttpStatus.NOT_FOUND, "No screening for transaction " + transactionId));
    }

    @Transactional(readOnly = true)
    public CustomerProfile findProfile(String customerId) {
        return profiles.findById(customerId).orElseThrow(() ->
                new FraudRuleException(HttpStatus.NOT_FOUND, "Unknown customer " + customerId));
    }

    private FraudAlert findAlert(UUID alertId) {
        return alerts.findById(alertId).orElseThrow(() ->
                new FraudRuleException(HttpStatus.NOT_FOUND, "Unknown alert " + alertId));
    }
}
