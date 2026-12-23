package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

/** Metrics of one committed daily load. The unique business date stops two loads of the same day. */
@Entity
@Table(name = "load_run")
public class LoadRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private LocalDate businessDate;
    @Column(nullable = false)
    private Instant startedAt;
    private int customersInserted;
    private int customersVersioned;
    private int customersCorrected;
    private int customersCompleted;
    private int customersInferred;
    private int salesLoaded;
    private int salesSkipped;

    protected LoadRun() {
    }

    public LoadRun(LocalDate businessDate, Instant startedAt) {
        this.businessDate = businessDate;
        this.startedAt = startedAt;
    }

    public void recordCustomers(int inserted, int versioned, int corrected, int completed) {
        this.customersInserted = inserted;
        this.customersVersioned = versioned;
        this.customersCorrected = corrected;
        this.customersCompleted = completed;
    }

    public void recordSales(int loaded, int skipped, int inferred) {
        this.salesLoaded = loaded;
        this.salesSkipped = skipped;
        this.customersInferred = inferred;
    }

    public Long getId() { return id; }
    public LocalDate getBusinessDate() { return businessDate; }
    public Instant getStartedAt() { return startedAt; }
    public int getCustomersInserted() { return customersInserted; }
    public int getCustomersVersioned() { return customersVersioned; }
    public int getCustomersCorrected() { return customersCorrected; }
    public int getCustomersCompleted() { return customersCompleted; }
    public int getCustomersInferred() { return customersInferred; }
    public int getSalesLoaded() { return salesLoaded; }
    public int getSalesSkipped() { return salesSkipped; }
}
