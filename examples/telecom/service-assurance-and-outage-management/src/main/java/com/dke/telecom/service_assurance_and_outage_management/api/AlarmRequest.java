package com.dke.telecom.service_assurance_and_outage_management.api;

import com.dke.telecom.service_assurance_and_outage_management.domain.AlarmSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record AlarmRequest(
        @NotBlank String sourceAlarmId,
        @NotBlank String siteId,
        @NotBlank String alarmType,
        @NotNull AlarmSeverity severity,
        @NotNull Instant raisedAt) {
}
