package com.dke.banking.fraud_detection.api;

import com.dke.banking.fraud_detection.domain.AlertStatus;
import com.dke.banking.fraud_detection.domain.FraudAlert;

import java.time.Instant;
import java.util.UUID;

public record AlertResponse(UUID id, String transactionId, String customerId, int riskScore,
                            AlertStatus status, String assignedTo, String resolutionNote,
                            Instant createdAt, Instant resolvedAt) {

    public static AlertResponse from(FraudAlert a) {
        return new AlertResponse(a.getId(), a.getTransactionId(), a.getCustomerId(), a.getRiskScore(),
                a.getStatus(), a.getAssignedTo(), a.getResolutionNote(), a.getCreatedAt(), a.getResolvedAt());
    }
}
