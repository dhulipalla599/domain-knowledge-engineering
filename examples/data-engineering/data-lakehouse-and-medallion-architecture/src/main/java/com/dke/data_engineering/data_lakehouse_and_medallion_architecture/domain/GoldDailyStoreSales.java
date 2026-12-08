package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Gold: business-ready daily revenue per store, rebuilt per business date from Silver. */
@Entity
@Table(name = "gold_daily_store_sales",
       uniqueConstraints = @UniqueConstraint(columnNames = {"businessDate", "storeId"}))
public class GoldDailyStoreSales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate businessDate;

    @Column(nullable = false)
    private String storeId;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal netRevenue;

    private long unitsSold;
    private long orderLines;

    @Column(nullable = false)
    private Long refreshedByRunId;

    protected GoldDailyStoreSales() {
    }

    public GoldDailyStoreSales(LocalDate businessDate, String storeId, BigDecimal netRevenue,
                               long unitsSold, long orderLines, Long refreshedByRunId) {
        this.businessDate = businessDate;
        this.storeId = storeId;
        this.netRevenue = netRevenue;
        this.unitsSold = unitsSold;
        this.orderLines = orderLines;
        this.refreshedByRunId = refreshedByRunId;
    }

    public LocalDate getBusinessDate() { return businessDate; }
    public String getStoreId() { return storeId; }
    public BigDecimal getNetRevenue() { return netRevenue; }
    public long getUnitsSold() { return unitsSold; }
    public long getOrderLines() { return orderLines; }
    public Long getRefreshedByRunId() { return refreshedByRunId; }
}
