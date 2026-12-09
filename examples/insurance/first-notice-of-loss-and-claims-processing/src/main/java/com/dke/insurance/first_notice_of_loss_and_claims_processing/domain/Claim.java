package com.dke.insurance.first_notice_of_loss_and_claims_processing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A claim opened by a First Notice of Loss and moved through adjusting to payment. */
@Entity
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    @Column(nullable = false)
    private String policyNumber;

    @Column(nullable = false)
    private LocalDate lossDate;

    @Column(nullable = false)
    private LocalDate reportedOn;

    @Column(nullable = false)
    private String peril;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal reserveAmount;

    private int fraudScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status = ClaimStatus.REPORTED;

    private String statusReason;

    @Column(precision = 14, scale = 2)
    private BigDecimal paidAmount;

    private String paymentReference;

    protected Claim() {
    }

    public Claim(String idempotencyKey, String policyNumber, LocalDate lossDate, LocalDate reportedOn,
                 String peril, String description, BigDecimal reserveAmount) {
        this.idempotencyKey = idempotencyKey;
        this.policyNumber = policyNumber;
        this.lossDate = lossDate;
        this.reportedOn = reportedOn;
        this.peril = peril;
        this.description = description;
        this.reserveAmount = reserveAmount;
    }

    /** The only way status changes, so every caller gets the same transition rules. */
    public void moveTo(ClaimStatus target, String reason) {
        if (!status.canMoveTo(target)) {
            throw new IllegalStateException("Claim " + getClaimNumber() + " cannot move from " + status + " to " + target);
        }
        this.status = target;
        this.statusReason = reason;
    }

    public void recordFraudScore(int score) {
        this.fraudScore = score;
    }

    public void recordPayment(BigDecimal amount, String reference) {
        moveTo(ClaimStatus.PAID, "Payment issued");
        this.paidAmount = amount;
        this.paymentReference = reference;
        this.reserveAmount = BigDecimal.ZERO;
    }

    public String getClaimNumber() { return id == null ? "CLM-NEW" : "CLM-%06d".formatted(id); }
    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getPolicyNumber() { return policyNumber; }
    public LocalDate getLossDate() { return lossDate; }
    public LocalDate getReportedOn() { return reportedOn; }
    public String getPeril() { return peril; }
    public String getDescription() { return description; }
    public BigDecimal getReserveAmount() { return reserveAmount; }
    public int getFraudScore() { return fraudScore; }
    public ClaimStatus getStatus() { return status; }
    public String getStatusReason() { return statusReason; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public String getPaymentReference() { return paymentReference; }
}
