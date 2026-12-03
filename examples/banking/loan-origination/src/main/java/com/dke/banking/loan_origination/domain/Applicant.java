package com.dke.banking.loan_origination.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/** A customer who already passed onboarding/KYC. Income is the verified gross monthly income. */
@Entity
public class Applicant {

    @Id
    private String id;
    private String fullName;
    private BigDecimal monthlyIncome;

    protected Applicant() {
    }

    public Applicant(String id, String fullName, BigDecimal monthlyIncome) {
        this.id = id;
        this.fullName = fullName;
        this.monthlyIncome = monthlyIncome;
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public BigDecimal getMonthlyIncome() { return monthlyIncome; }
}
