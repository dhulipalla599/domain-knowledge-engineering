package com.dke.telecom.network_provisioning.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

/** A customer-facing port on an access node (for example a PON port on an OLT) in one exchange. */
@Entity
public class AccessPort {

    @Id
    private String portId;
    @Column(nullable = false)
    private String exchangeCode;
    private int maxBandwidthMbps;
    private int vlanId;
    private String assignedOrderId;
    @Version
    private Long version; // null until first persist, so Spring Data knows the entity is new

    protected AccessPort() {
    }

    public AccessPort(String portId, String exchangeCode, int maxBandwidthMbps, int vlanId) {
        this.portId = portId;
        this.exchangeCode = exchangeCode;
        this.maxBandwidthMbps = maxBandwidthMbps;
        this.vlanId = vlanId;
    }

    public boolean isFree() {
        return assignedOrderId == null;
    }

    public void assignTo(String orderId) {
        if (!isFree()) {
            throw new IllegalStateException("Port %s is already assigned to %s".formatted(portId, assignedOrderId));
        }
        this.assignedOrderId = orderId;
    }

    /** Compensation: give the port back to the free pool. */
    public void release() {
        this.assignedOrderId = null;
    }

    public String getPortId() { return portId; }
    public String getExchangeCode() { return exchangeCode; }
    public int getMaxBandwidthMbps() { return maxBandwidthMbps; }
    public int getVlanId() { return vlanId; }
    public String getAssignedOrderId() { return assignedOrderId; }
}
