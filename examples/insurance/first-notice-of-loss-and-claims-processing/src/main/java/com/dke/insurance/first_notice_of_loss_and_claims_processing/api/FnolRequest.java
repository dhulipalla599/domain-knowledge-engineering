package com.dke.insurance.first_notice_of_loss_and_claims_processing.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FnolRequest(
        @NotBlank String policyNumber,
        @NotNull @PastOrPresent LocalDate lossDate,
        @NotBlank String peril,
        @Size(max = 2000) String description,
        @NotNull @DecimalMin("0.00") BigDecimal estimatedLoss) {
}
