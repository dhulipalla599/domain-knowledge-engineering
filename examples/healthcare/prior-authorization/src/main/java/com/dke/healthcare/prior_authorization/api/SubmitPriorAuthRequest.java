package com.dke.healthcare.prior_authorization.api;

import com.dke.healthcare.prior_authorization.domain.Urgency;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record SubmitPriorAuthRequest(
        @NotBlank String memberId,
        @NotBlank @Pattern(regexp = "\\d{10}", message = "must be a 10-digit NPI") String providerNpi,
        @NotBlank String serviceCode,
        @NotBlank String diagnosisCode,
        @Min(1) @Max(999) int units,
        @NotNull LocalDate serviceDate,
        @NotNull Urgency urgency) {
}
