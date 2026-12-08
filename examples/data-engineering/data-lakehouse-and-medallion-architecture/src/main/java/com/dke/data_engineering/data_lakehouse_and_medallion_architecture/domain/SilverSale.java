package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Silver: one cleaned, typed, de-duplicated sale line, keyed by the source's order_line_id. */
@Entity
@Table(name = "silver_sale")
public class SilverSale {

    @Id
    private String orderLineId;

    @Column(nullable = false)
    private String storeId;

    @Column(nullable = false)
    private String sku;

    private int quantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private Instant soldAt;

    @Column(nullable = false)
    private LocalDate businessDate;

    @Column(nullable = false)
    private Long sourceRunId;

    protected SilverSale() {
    }

    public SilverSale(String orderLineId, String storeId, String sku, int quantity,
                      BigDecimal unitPrice, Instant soldAt, LocalDate businessDate) {
        this.orderLineId = orderLineId;
        this.storeId = storeId;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        this.soldAt = soldAt;
        this.businessDate = businessDate;
    }

    public SilverSale fromRun(Long runId) {
        this.sourceRunId = runId;
        return this;
    }

    public String getOrderLineId() { return orderLineId; }
    public String getStoreId() { return storeId; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getAmount() { return amount; }
    public Instant getSoldAt() { return soldAt; }
    public LocalDate getBusinessDate() { return businessDate; }
    public Long getSourceRunId() { return sourceRunId; }
}
