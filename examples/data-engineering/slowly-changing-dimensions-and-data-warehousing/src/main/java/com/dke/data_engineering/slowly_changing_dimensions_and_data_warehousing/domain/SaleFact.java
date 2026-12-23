package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/** One sale. customerKey points at the customer version that was valid on the sale date. */
@Entity
@Table(name = "fact_sale")
public class SaleFact {

    @Id
    private String saleId;
    @Column(nullable = false)
    private Long customerKey;
    @Column(nullable = false)
    private LocalDate saleDate;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private Long loadRunId;

    protected SaleFact() {
    }

    public SaleFact(String saleId, Long customerKey, LocalDate saleDate, BigDecimal amount, Long loadRunId) {
        this.saleId = saleId;
        this.customerKey = customerKey;
        this.saleDate = saleDate;
        this.amount = amount;
        this.loadRunId = loadRunId;
    }

    public String getSaleId() { return saleId; }
    public Long getCustomerKey() { return customerKey; }
    public LocalDate getSaleDate() { return saleDate; }
    public BigDecimal getAmount() { return amount; }
    public Long getLoadRunId() { return loadRunId; }
}
