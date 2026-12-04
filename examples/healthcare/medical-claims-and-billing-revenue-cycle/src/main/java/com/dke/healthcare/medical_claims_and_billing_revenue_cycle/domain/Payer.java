package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** A health plan the practice bills, with its contractual timely-filing limit. */
@Entity
public class Payer {

    @Id
    private String id;
    private String name;
    private int timelyFilingDays;

    protected Payer() {
    }

    public Payer(String id, String name, int timelyFilingDays) {
        this.id = id;
        this.name = name;
        this.timelyFilingDays = timelyFilingDays;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getTimelyFilingDays() { return timelyFilingDays; }
}
