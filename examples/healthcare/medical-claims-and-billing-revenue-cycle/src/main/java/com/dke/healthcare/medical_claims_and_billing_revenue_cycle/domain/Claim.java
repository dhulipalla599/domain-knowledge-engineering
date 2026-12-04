package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** A professional claim for one patient encounter. All state changes go through {@link #moveTo}. */
@Entity
public class Claim {

    @Id
    private String id;
    @Column(unique = true, nullable = false)
    private String encounterId;
    private String patientName;
    private String memberId;
    private String payerId;
    private String billingProviderNpi;
    private LocalDate serviceDate;
    /** ICD-10-CM codes, comma separated, in pointer order. */
    private String diagnosisCodes;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    private BigDecimal totalCharge;
    private BigDecimal paidAmount;
    private BigDecimal patientResponsibility;
    private String payerClaimControlNumber;
    private String rejectionReason;
    private String remittanceTrace;
    private Instant submittedAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "claim", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("lineNumber")
    private List<ClaimLine> lines = new ArrayList<>();

    protected Claim() {
    }

    public Claim(String encounterId, String patientName, String memberId, String payerId,
                 String billingProviderNpi, LocalDate serviceDate, List<String> diagnosisCodes) {
        this.id = "clm-" + UUID.randomUUID().toString().substring(0, 8);
        this.encounterId = encounterId;
        this.patientName = patientName;
        this.memberId = memberId;
        this.payerId = payerId;
        this.billingProviderNpi = billingProviderNpi;
        this.serviceDate = serviceDate;
        this.diagnosisCodes = String.join(",", diagnosisCodes);
        this.status = ClaimStatus.DRAFT;
        this.totalCharge = BigDecimal.ZERO.setScale(2);
    }

    public void addLine(String procedureCode, int units, BigDecimal chargeAmount, int diagnosisPointer) {
        lines.add(new ClaimLine(this, lines.size() + 1, procedureCode, units, chargeAmount, diagnosisPointer));
        totalCharge = totalCharge.add(chargeAmount);
    }

    private void moveTo(ClaimStatus target) {
        if (!status.canMoveTo(target)) {
            throw new IllegalStateException("Claim %s cannot move from %s to %s".formatted(id, status, target));
        }
        status = target;
    }

    public void markSubmitted(Instant at) {
        moveTo(ClaimStatus.SUBMITTED);
        submittedAt = at;
        rejectionReason = null;
    }

    public void markAccepted(String payerClaimControlNumber) {
        moveTo(ClaimStatus.ACCEPTED);
        this.payerClaimControlNumber = payerClaimControlNumber;
    }

    public void markRejected(String reason) {
        moveTo(ClaimStatus.REJECTED);
        this.rejectionReason = reason;
    }

    /** Posts an 835 remittance: zero paid means the payer denied the claim. */
    public void applyRemittance(String traceNumber, BigDecimal paid, BigDecimal patientShare) {
        moveTo(paid.signum() > 0 ? ClaimStatus.PAID : ClaimStatus.DENIED);
        this.remittanceTrace = traceNumber;
        this.paidAmount = paid;
        this.patientResponsibility = patientShare;
    }

    public List<String> diagnosisCodeList() {
        return diagnosisCodes == null || diagnosisCodes.isBlank() ? List.of() : Arrays.asList(diagnosisCodes.split(","));
    }

    public String getId() { return id; }
    public String getEncounterId() { return encounterId; }
    public String getPatientName() { return patientName; }
    public String getMemberId() { return memberId; }
    public String getPayerId() { return payerId; }
    public String getBillingProviderNpi() { return billingProviderNpi; }
    public LocalDate getServiceDate() { return serviceDate; }
    public ClaimStatus getStatus() { return status; }
    public BigDecimal getTotalCharge() { return totalCharge; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public BigDecimal getPatientResponsibility() { return patientResponsibility; }
    public String getPayerClaimControlNumber() { return payerClaimControlNumber; }
    public String getRejectionReason() { return rejectionReason; }
    public String getRemittanceTrace() { return remittanceTrace; }
    public List<ClaimLine> getLines() { return List.copyOf(lines); }
}
