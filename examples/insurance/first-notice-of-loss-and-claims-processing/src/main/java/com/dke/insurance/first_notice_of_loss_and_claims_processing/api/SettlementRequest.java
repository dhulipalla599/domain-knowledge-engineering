package com.dke.insurance.first_notice_of_loss_and_claims_processing.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SettlementRequest(
        @NotBlank String adjusterId,
        @NotNull @DecimalMin("0.01") BigDecimal assessedLoss) {
}
