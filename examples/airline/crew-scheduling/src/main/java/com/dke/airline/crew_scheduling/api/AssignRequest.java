package com.dke.airline.crew_scheduling.api;

import jakarta.validation.constraints.NotBlank;

public record AssignRequest(@NotBlank String crewId, @NotBlank String pairingCode) {
}
