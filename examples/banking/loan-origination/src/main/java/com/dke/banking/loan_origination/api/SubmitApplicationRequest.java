package com.dke.banking.loan_origination.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Product limits for the example's unsecured personal loan. */
public record SubmitApplicationRequest(
        @NotBlank String applicantId,
        @NotNull @DecimalMin("1000.00") @DecimalMax("50000.00") @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @Min(12) @Max(84) int termMonths,
        boolean creditCheckConsent) {
}
