package com.dke.telecom.network_provisioning.api;

import com.dke.telecom.network_provisioning.domain.OrderStatus;
import com.dke.telecom.network_provisioning.domain.ProvisioningOrder;

public record ProvisioningOrderView(String orderId, String externalOrderId, String accountId,
                                    String exchangeCode, int bandwidthMbps, OrderStatus status,
                                    String portId, Integer vlanId, String failureReason) {

    static ProvisioningOrderView of(ProvisioningOrder o) {
        return new ProvisioningOrderView(o.getOrderId(), o.getExternalOrderId(), o.getAccountId(),
                o.getExchangeCode(), o.getBandwidthMbps(), o.getStatus(), o.getPortId(), o.getVlanId(),
                o.getFailureReason());
    }
}
