package com.dke.banking.fraud_detection.api;

import com.dke.banking.fraud_detection.domain.AlertStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Request bodies for the analyst actions on an alert. */
public final class AlertRequests {

    private AlertRequests() {
    }

    public record Assign(@NotBlank String analyst) {
    }

    public record Resolve(@NotNull AlertStatus outcome, @NotBlank String analyst,
                          @NotBlank @Size(min = 10, max = 500) String note) {
    }
}
