package com.dke.banking.fraud_detection.api;

import com.dke.banking.fraud_detection.domain.Decision;
import com.dke.banking.fraud_detection.domain.Screening;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ScreeningResponse(UUID id, String transactionId, String customerId, BigDecimal amount,
                                String currency, int riskScore, Decision decision, List<String> reasons) {

    public static ScreeningResponse from(Screening s) {
        return new ScreeningResponse(s.getId(), s.getTransactionId(), s.getCustomerId(), s.getAmount(),
                s.getCurrency(), s.getRiskScore(), s.getDecision(), s.reasonList());
    }
}
