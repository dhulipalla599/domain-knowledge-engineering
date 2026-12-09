package com.dke.insurance.first_notice_of_loss_and_claims_processing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

/** The in-force policy a loss is reported against (owned by policy administration; read-only here). */
@Entity
public class Policy {

    @Id
    private String policyNumber;

    @Column(nullable = false)
    private String holderName;

    @Column(nullable = false)
    private LocalDate effectiveFrom;

    /** Inclusive. A mid-term cancellation shortens this date. */
    @Column(nullable = false)
    private LocalDate effectiveTo;

    /** Comma-separated perils, e.g. FIRE,STORM,THEFT. */
    @Column(nullable = false)
    private String coveredPerils;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal coverageLimit;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal deductible;

    protected Policy() {
    }

    public Policy(String policyNumber, String holderName, LocalDate effectiveFrom, LocalDate effectiveTo,
                  String coveredPerils, BigDecimal coverageLimit, BigDecimal deductible) {
        this.policyNumber = policyNumber;
        this.holderName = holderName;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.coveredPerils = coveredPerils;
        this.coverageLimit = coverageLimit;
        this.deductible = deductible;
    }

    /** Coverage follows the date of loss, not the date it is reported. */
    public boolean isInForceOn(LocalDate lossDate) {
        return !lossDate.isBefore(effectiveFrom) && !lossDate.isAfter(effectiveTo);
    }

    public boolean coversPeril(String peril) {
        return Arrays.stream(coveredPerils.split(",")).map(String::trim).anyMatch(peril::equalsIgnoreCase);
    }

    /** Deductible first, then cap at the limit. Never negative. */
    public BigDecimal payableFor(BigDecimal assessedLoss) {
        BigDecimal net = assessedLoss.subtract(deductible).max(BigDecimal.ZERO);
        return net.min(coverageLimit);
    }

    public String getPolicyNumber() { return policyNumber; }
    public String getHolderName() { return holderName; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public LocalDate getEffectiveTo() { return effectiveTo; }
    public String getCoveredPerils() { return coveredPerils; }
    public BigDecimal getCoverageLimit() { return coverageLimit; }
    public BigDecimal getDeductible() { return deductible; }
}
