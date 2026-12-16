package com.dke.airline.irregular_operations_irops_and_rebooking.api;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.DisruptionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record DisruptionRequest(@NotBlank String flightNumber, @NotNull DisruptionType type,
                                @PositiveOrZero int delayMinutes, @NotBlank String reason) {
}
