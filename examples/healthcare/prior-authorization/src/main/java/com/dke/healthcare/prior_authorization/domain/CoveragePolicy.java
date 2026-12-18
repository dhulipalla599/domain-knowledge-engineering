package com.dke.healthcare.prior_authorization.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Arrays;

/**
 * Payer medical policy for one service code (CPT/HCPCS): whether it needs prior authorization
 * and the simplified, machine-checkable criteria under which it can be auto-approved.
 */
@Entity
@Table(name = "coverage_policy")
public class CoveragePolicy {

    @Id
    private String serviceCode;
    @Column(nullable = false)
    private String description;
    private boolean authRequired;
    private int maxUnits;
    /** Comma-separated ICD-10-CM prefixes that satisfy the criteria, e.g. "G43,R51". */
    private String approvedDiagnosisPrefixes;

    protected CoveragePolicy() {
    }

    public CoveragePolicy(String serviceCode, String description, boolean authRequired,
                          int maxUnits, String approvedDiagnosisPrefixes) {
        this.serviceCode = serviceCode;
        this.description = description;
        this.authRequired = authRequired;
        this.maxUnits = maxUnits;
        this.approvedDiagnosisPrefixes = approvedDiagnosisPrefixes;
    }

    /** True only when both the diagnosis and the requested units fall inside the policy. */
    public boolean meetsAutoApprovalCriteria(String diagnosisCode, int units) {
        if (units > maxUnits || approvedDiagnosisPrefixes == null) {
            return false;
        }
        String dx = diagnosisCode.replace(".", "").toUpperCase();
        return Arrays.stream(approvedDiagnosisPrefixes.split(","))
                .map(String::trim)
                .anyMatch(prefix -> !prefix.isEmpty() && dx.startsWith(prefix));
    }

    public String getServiceCode() { return serviceCode; }
    public String getDescription() { return description; }
    public boolean isAuthRequired() { return authRequired; }
    public int getMaxUnits() { return maxUnits; }
}
