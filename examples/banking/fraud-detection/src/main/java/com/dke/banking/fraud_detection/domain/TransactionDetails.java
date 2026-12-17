package com.dke.banking.fraud_detection.domain;

import java.math.BigDecimal;
import java.time.Instant;

/** The payment being screened, as received from the card or payments platform. */
public record TransactionDetails(
        String transactionId,
        String customerId,
        BigDecimal amount,
        String currency,
        String merchantName,
        String mcc,
        String country,
        String deviceId,
        Instant occurredAt) {
}
