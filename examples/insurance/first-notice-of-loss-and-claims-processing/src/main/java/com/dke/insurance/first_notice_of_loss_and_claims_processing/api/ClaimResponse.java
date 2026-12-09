package com.dke.insurance.first_notice_of_loss_and_claims_processing.api;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Claim;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.ClaimStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ClaimResponse(Long id, String claimNumber, String policyNumber, ClaimStatus status,
                            String statusReason, String peril, LocalDate lossDate, LocalDate reportedOn,
                            BigDecimal reserveAmount, int fraudScore, BigDecimal paidAmount,
                            String paymentReference) {

    static ClaimResponse from(Claim c) {
        return new ClaimResponse(c.getId(), c.getClaimNumber(), c.getPolicyNumber(), c.getStatus(),
                c.getStatusReason(), c.getPeril(), c.getLossDate(), c.getReportedOn(), c.getReserveAmount(),
                c.getFraudScore(), c.getPaidAmount(), c.getPaymentReference());
    }
}
