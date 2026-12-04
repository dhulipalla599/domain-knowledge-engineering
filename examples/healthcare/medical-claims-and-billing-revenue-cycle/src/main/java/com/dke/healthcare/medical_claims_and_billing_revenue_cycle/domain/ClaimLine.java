package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

/** One billed service: a CPT/HCPCS procedure code, units, charge and a pointer to the claim's diagnoses. */
@Entity
public class ClaimLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "claim_id")
    private Claim claim;

    private int lineNumber;
    private String procedureCode;
    private int units;
    private BigDecimal chargeAmount;
    /** 1-based index into the claim's diagnosis codes (837P allows up to 4 pointers; one is enough here). */
    private int diagnosisPointer;

    protected ClaimLine() {
    }

    ClaimLine(Claim claim, int lineNumber, String procedureCode, int units, BigDecimal chargeAmount, int diagnosisPointer) {
        this.claim = claim;
        this.lineNumber = lineNumber;
        this.procedureCode = procedureCode;
        this.units = units;
        this.chargeAmount = chargeAmount;
        this.diagnosisPointer = diagnosisPointer;
    }

    public int getLineNumber() { return lineNumber; }
    public String getProcedureCode() { return procedureCode; }
    public int getUnits() { return units; }
    public BigDecimal getChargeAmount() { return chargeAmount; }
    public int getDiagnosisPointer() { return diagnosisPointer; }
}
