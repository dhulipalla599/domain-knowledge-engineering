package com.dke.insurance.claims_fraud_detection.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Version;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.springframework.http.HttpStatus;

/** The current fraud view of one claim: latest score, why, and where the investigation stands. */
@Entity
public class FraudScreening {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String claimNumber;
    @Column(nullable = false)
    private String claimantId;
    private String payoutAccountToken;
    private int claimVersion;
    private int score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScreeningStatus status = ScreeningStatus.SCREENED;

    /** Flags raised by the latest assessment. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "screening_indicator", joinColumns = @JoinColumn(name = "screening_id"))
    @Column(name = "indicator", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<Indicator> indicators = new HashSet<>();

    /** Flags an investigator has already looked at and cleared. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reviewed_indicator", joinColumns = @JoinColumn(name = "screening_id"))
    @Column(name = "indicator", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<Indicator> reviewedIndicators = new HashSet<>();

    private String investigatorId;
    private String approverId;
    private String evidence;

    @Version
    private int rowVersion;

    protected FraudScreening() {
    }

    public FraudScreening(String claimNumber, String claimantId) {
        this.claimNumber = claimNumber;
        this.claimantId = claimantId;
    }

    public void recordAssessment(int claimVersion, String payoutAccountToken, int score, Set<Indicator> found) {
        this.claimVersion = claimVersion;
        this.payoutAccountToken = payoutAccountToken;
        this.score = score;
        this.indicators.clear();
        this.indicators.addAll(found);
    }

    /** High score, not already with SIU, and showing something an investigator has not already cleared. */
    public boolean needsReferral(int threshold) {
        return score >= threshold
                && status.canMoveTo(ScreeningStatus.REFERRED)
                && !reviewedIndicators.containsAll(indicators);
    }

    public void refer() {
        moveTo(ScreeningStatus.REFERRED);
        investigatorId = null;
        approverId = null;
        evidence = null;
    }

    public void clearAutomatically() {
        moveTo(ScreeningStatus.CLEARED);
    }

    public void assignTo(String investigatorId) {
        moveTo(ScreeningStatus.UNDER_INVESTIGATION);
        this.investigatorId = investigatorId;
    }

    public void clearAfterInvestigation(String investigatorId, String evidence) {
        requireAssigned(investigatorId);
        moveTo(ScreeningStatus.CLEARED);
        this.evidence = evidence;
        this.reviewedIndicators.addAll(indicators);
    }

    /** Fraud is a serious finding: it needs evidence and a second person, never just a score. */
    public void confirmFraud(String investigatorId, String approverId, String evidence) {
        requireAssigned(investigatorId);
        if (evidence == null || evidence.isBlank()) {
            throw new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY, "EVIDENCE_REQUIRED",
                    "Confirming fraud requires documented evidence; a score is not evidence");
        }
        if (approverId == null || approverId.isBlank() || approverId.equals(investigatorId)) {
            throw new RuleViolationException(HttpStatus.UNPROCESSABLE_ENTITY, "SECOND_APPROVER_REQUIRED",
                    "Confirming fraud requires approval by someone other than the investigator");
        }
        moveTo(ScreeningStatus.FRAUD_CONFIRMED);
        this.approverId = approverId;
        this.evidence = evidence;
    }

    private void requireAssigned(String investigatorId) {
        if (status == ScreeningStatus.UNDER_INVESTIGATION && !investigatorId.equals(this.investigatorId)) {
            throw new RuleViolationException(HttpStatus.FORBIDDEN, "NOT_ASSIGNED_INVESTIGATOR",
                    "Claim %s is assigned to another investigator".formatted(claimNumber));
        }
    }

    private void moveTo(ScreeningStatus next) {
        if (!status.canMoveTo(next)) {
            throw new RuleViolationException(HttpStatus.CONFLICT, "ILLEGAL_TRANSITION",
                    "Claim %s cannot move from %s to %s".formatted(claimNumber, status, next));
        }
        status = next;
    }

    /** A copy in declaration order, safe to put in events and responses. */
    public Set<Indicator> getIndicators() {
        Set<Indicator> copy = EnumSet.noneOf(Indicator.class);
        copy.addAll(indicators);
        return copy;
    }

    public Long getId() {
        return id;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public int getClaimVersion() {
        return claimVersion;
    }

    public int getScore() {
        return score;
    }

    public ScreeningStatus getStatus() {
        return status;
    }

    public String getInvestigatorId() {
        return investigatorId;
    }

    public String getApproverId() {
        return approverId;
    }

    public String getEvidence() {
        return evidence;
    }
}
