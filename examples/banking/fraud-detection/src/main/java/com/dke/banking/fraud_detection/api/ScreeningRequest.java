package com.dke.banking.fraud_detection.api;

import com.dke.banking.fraud_detection.domain.TransactionDetails;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

public record ScreeningRequest(
        @NotBlank String transactionId,
        @NotBlank String customerId,
        @NotNull @Positive @Digits(integer = 15, fraction = 2) BigDecimal amount,
        @NotNull @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotBlank String merchantName,
        @NotNull @Pattern(regexp = "\\d{4}") String mcc,
        @NotNull @Pattern(regexp = "[A-Z]{2}") String country,
        String deviceId,
        @NotNull Instant occurredAt) {

    public TransactionDetails toDetails() {
        return new TransactionDetails(transactionId, customerId, amount, currency, merchantName, mcc,
                country, deviceId, occurredAt);
    }
}
