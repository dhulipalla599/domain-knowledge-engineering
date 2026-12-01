package com.dke.telecom.network_provisioning.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import java.time.Instant;

/** A request to switch on one access service (here: a fibre broadband line) on the network. */
@Entity
public class ProvisioningOrder {

    @Id
    private String orderId;
    @Column(nullable = false, unique = true)
    private String externalOrderId;
    @Column(nullable = false)
    private String accountId;
    @Column(nullable = false)
    private String exchangeCode;
    private int bandwidthMbps;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    private String portId;
    private Integer vlanId;
    private String failureReason;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version; // null until first persist, so Spring Data knows the entity is new

    protected ProvisioningOrder() {
    }

    public ProvisioningOrder(String orderId, String externalOrderId, String accountId,
                             String exchangeCode, int bandwidthMbps, Instant now) {
        this.orderId = orderId;
        this.externalOrderId = externalOrderId;
        this.accountId = accountId;
        this.exchangeCode = exchangeCode;
        this.bandwidthMbps = bandwidthMbps;
        this.status = OrderStatus.RECEIVED;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void reserve(String portId, int vlanId, Instant now) {
        moveTo(OrderStatus.RESOURCES_RESERVED, now);
        this.portId = portId;
        this.vlanId = vlanId;
    }

    public void startActivation(Instant now) {
        moveTo(OrderStatus.ACTIVATING, now);
    }

    public void activate(Instant now) {
        moveTo(OrderStatus.ACTIVE, now);
    }

    public void fail(String reason, Instant now) {
        moveTo(OrderStatus.FAILED, now);
        this.failureReason = reason;
    }

    public void cancel(Instant now) {
        moveTo(OrderStatus.CANCELLED, now);
    }

    /** True when the same external order id arrives again with the same business content. */
    public boolean sameRequestAs(String accountId, String exchangeCode, int bandwidthMbps) {
        return this.accountId.equals(accountId) && this.exchangeCode.equals(exchangeCode)
                && this.bandwidthMbps == bandwidthMbps;
    }

    private void moveTo(OrderStatus next, Instant now) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(
                    "Order %s cannot move from %s to %s".formatted(orderId, status, next));
        }
        this.status = next;
        this.updatedAt = now;
    }

    public String getOrderId() { return orderId; }
    public String getExternalOrderId() { return externalOrderId; }
    public String getAccountId() { return accountId; }
    public String getExchangeCode() { return exchangeCode; }
    public int getBandwidthMbps() { return bandwidthMbps; }
    public OrderStatus getStatus() { return status; }
    public String getPortId() { return portId; }
    public Integer getVlanId() { return vlanId; }
    public String getFailureReason() { return failureReason; }
    public Instant getUpdatedAt() { return updatedAt; }
}
