package com.dke.insurance.claims_fraud_detection.api;

import com.dke.insurance.claims_fraud_detection.domain.FraudScreening;
import com.dke.insurance.claims_fraud_detection.domain.Indicator;
import com.dke.insurance.claims_fraud_detection.domain.ScreeningStatus;
import com.dke.insurance.claims_fraud_detection.service.ClaimFacts;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Request and response bodies. */
public final class ApiModels {

    private ApiModels() {
    }

    public record ScreenClaimRequest(
            @NotBlank String claimNumber,
            @Min(1) int claimVersion,
            @NotBlank String claimantId,
            @NotBlank String payoutAccountToken,
            @NotNull LocalDate policyInception,
            @NotNull LocalDate lossDate,
            @NotNull LocalDate reportedOn,
            @NotNull @Positive BigDecimal claimedAmount,
            @NotNull @Positive BigDecimal insuredValue,
            @Min(0) int claimsLast12Months) {

        ClaimFacts toFacts() {
            return new ClaimFacts(claimNumber, claimVersion, claimantId, payoutAccountToken, policyInception,
                    lossDate, reportedOn, claimedAmount, insuredValue, claimsLast12Months);
        }
    }

    public record AssignRequest(@NotBlank String investigatorId) {
    }

    public enum Outcome { CLEARED, FRAUD_CONFIRMED }

    public record OutcomeRequest(@NotNull Outcome outcome, @NotBlank String investigatorId,
                                 String approverId, String evidence) {
    }

    public record IndicatorView(Indicator code, int points, String description) {
    }

    /** For staff only. Never expose the score or indicators to the claimant. */
    public record ScreeningResponse(Long id, String claimNumber, int claimVersion, ScreeningStatus status, int score,
                                    List<IndicatorView> indicators, String investigatorId, String approverId,
                                    String evidence) {

        static ScreeningResponse from(FraudScreening s) {
            return new ScreeningResponse(s.getId(), s.getClaimNumber(), s.getClaimVersion(), s.getStatus(),
                    s.getScore(),
                    s.getIndicators().stream().map(i -> new IndicatorView(i, i.points(), i.description())).toList(),
                    s.getInvestigatorId(), s.getApproverId(), s.getEvidence());
        }
    }
}
