package com.dke.logistics.package_tracking_and_visibility.api;

import com.dke.logistics.package_tracking_and_visibility.domain.ScanType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/** A scan pushed by a carrier or our own hub scanners. */
public record ScanRequest(@NotBlank String eventId, @NotBlank String trackingNumber,
                          @NotNull ScanType scanType, @NotBlank String location,
                          @NotNull Instant occurredAt) {
}
