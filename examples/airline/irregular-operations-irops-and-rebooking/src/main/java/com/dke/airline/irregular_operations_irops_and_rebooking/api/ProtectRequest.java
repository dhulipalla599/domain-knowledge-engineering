package com.dke.airline.irregular_operations_irops_and_rebooking.api;

import jakarta.validation.constraints.NotBlank;

public record ProtectRequest(@NotBlank String flightNumber) {
}
