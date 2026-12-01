package com.dke.telecom.network_provisioning.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ProvisioningOrderRequest(
        @NotBlank String externalOrderId,
        @NotBlank String accountId,
        @NotBlank String exchangeCode,
        @Min(10) @Max(10000) int bandwidthMbps) {
}
