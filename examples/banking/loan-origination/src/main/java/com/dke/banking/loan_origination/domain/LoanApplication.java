package com.dke.banking.loan_origination.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** The aggregate root: one customer's request for one loan, from submission to funding. */
@Entity
public class LoanApplication {

    @Id
    private UUID id;
    @Column(unique = true, nullable = false)
    private String idempotencyKey;
    private String applicantId;
    @Column(precision = 12, scale = 2)
    private BigDecimal amount;
    private int termMonths;
    @Enumerated(EnumType.STRING)
    private LoanStatus status;
    @Column(precision = 5, scale = 2)
    private BigDecimal apr;
    @Column(precision = 12, scale = 2)
    private BigDecimal monthlyPayment;
    @Column(precision = 6, scale = 4)
    private BigDecimal debtToIncome;
    private String decisionReasons;
    private Instant submittedAt;
    private Instant decidedAt;
    private Instant offerExpiresAt;
    private String disbursementReference;
    @Version
    private long version;

    protected LoanApplication() {
    }

    public LoanApplication(String idempotencyKey, String applicantId, BigDecimal amount, int termMonths, Instant now) {
        this.id = UUID.randomUUID();
        this.idempotencyKey = idempotencyKey;
        this.applicantId = applicantId;
        this.amount = amount;
        this.termMonths = termMonths;
        this.status = LoanStatus.SUBMITTED;
        this.submittedAt = now;
    }

    /** Records the automated underwriting outcome and the proposed terms. */
    public void recordDecision(LoanStatus outcome, BigDecimal apr, BigDecimal monthlyPayment, BigDecimal debtToIncome,
                               List<String> reasons, Instant now, Instant offerExpiresAt) {
        transitionTo(outcome);
        this.apr = apr;
        this.monthlyPayment = monthlyPayment;
        this.debtToIncome = debtToIncome;
        this.decisionReasons = String.join(",", reasons);
        this.decidedAt = now;
        this.offerExpiresAt = outcome == LoanStatus.APPROVED ? offerExpiresAt : null;
    }

    /** A human underwriter resolves a REFERRED application. */
    public void resolveReferral(boolean approve, String note, Instant now, Instant offerExpiresAt) {
        transitionTo(approve ? LoanStatus.APPROVED : LoanStatus.DECLINED);
        this.decisionReasons = (decisionReasons == null || decisionReasons.isBlank() ? "" : decisionReasons + ",")
                + (approve ? "UNDERWRITER_APPROVED" : "UNDERWRITER_DECLINED") + (note == null ? "" : ":" + note);
        this.decidedAt = now;
        this.offerExpiresAt = approve ? offerExpiresAt : null;
    }

    public void acceptOffer(Instant now) {
        if (status == LoanStatus.APPROVED && offerExpiresAt != null && now.isAfter(offerExpiresAt)) {
            throw new BusinessRuleException(BusinessRuleException.Code.OFFER_EXPIRED,
                    "Offer expired at " + offerExpiresAt + "; the applicant must re-apply");
        }
        transitionTo(LoanStatus.ACCEPTED);
    }

    public void markFunded(String disbursementReference) {
        transitionTo(LoanStatus.FUNDED);
        this.disbursementReference = disbursementReference;
    }

    private void transitionTo(LoanStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new BusinessRuleException(BusinessRuleException.Code.ILLEGAL_STATE,
                    "Cannot move application from " + status + " to " + next);
        }
        this.status = next;
    }

    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getApplicantId() { return applicantId; }
    public BigDecimal getAmount() { return amount; }
    public int getTermMonths() { return termMonths; }
    public LoanStatus getStatus() { return status; }
    public BigDecimal getApr() { return apr; }
    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    public BigDecimal getDebtToIncome() { return debtToIncome; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getDecidedAt() { return decidedAt; }
    public Instant getOfferExpiresAt() { return offerExpiresAt; }
    public String getDisbursementReference() { return disbursementReference; }

    public List<String> getReasons() {
        return decisionReasons == null || decisionReasons.isBlank() ? List.of() : Arrays.asList(decisionReasons.split(","));
    }
}
