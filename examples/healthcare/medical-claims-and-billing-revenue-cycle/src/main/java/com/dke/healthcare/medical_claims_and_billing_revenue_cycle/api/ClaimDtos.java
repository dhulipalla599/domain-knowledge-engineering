package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Claim;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimLine;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Request and response records for the claims API. */
public final class ClaimDtos {

    private ClaimDtos() {
    }

    public record CreateClaimRequest(
            @NotBlank String encounterId,
            @NotBlank String patientName,
            @NotBlank String memberId,
            @NotBlank String payerId,
            @NotBlank @Pattern(regexp = "\\d{10}", message = "must be a 10-digit NPI") String billingProviderNpi,
            @NotNull LocalDate serviceDate,
            @NotEmpty @Size(max = 12) List<@NotBlank String> diagnosisCodes,
            @NotEmpty List<@Valid LineRequest> lines) {
    }

    public record LineRequest(
            @NotBlank String procedureCode,
            @Min(1) int units,
            @NotNull @DecimalMin("0.01") @Digits(integer = 9, fraction = 2) BigDecimal chargeAmount,
            @Min(1) int diagnosisPointer) {
    }

    public record RemittanceRequest(
            @NotBlank String traceNumber,
            @NotNull @DecimalMin("0.00") @Digits(integer = 9, fraction = 2) BigDecimal paidAmount,
            @NotNull List<@Valid AdjustmentRequest> adjustments) {
    }

    /** A CAS adjustment: group CO (contractual), PR (patient responsibility) or OA (other), plus a CARC code. */
    public record AdjustmentRequest(
            @NotBlank @Pattern(regexp = "CO|PR|OA|PI", message = "must be CO, PR, OA or PI") String groupCode,
            @NotBlank String reasonCode,
            @NotNull @Digits(integer = 9, fraction = 2) BigDecimal amount) {
    }

    public record LineResponse(int lineNumber, String procedureCode, int units, BigDecimal chargeAmount, int diagnosisPointer) {
        static LineResponse from(ClaimLine l) {
            return new LineResponse(l.getLineNumber(), l.getProcedureCode(), l.getUnits(), l.getChargeAmount(), l.getDiagnosisPointer());
        }
    }

    public record ClaimResponse(String id, String encounterId, String patientName, String payerId, LocalDate serviceDate,
                                List<String> diagnosisCodes, ClaimStatus status, BigDecimal totalCharge, BigDecimal paidAmount,
                                BigDecimal patientResponsibility, String payerClaimControlNumber, String rejectionReason,
                                List<LineResponse> lines) {
        static ClaimResponse from(Claim c) {
            return new ClaimResponse(c.getId(), c.getEncounterId(), c.getPatientName(), c.getPayerId(), c.getServiceDate(),
                    c.diagnosisCodeList(), c.getStatus(), c.getTotalCharge(), c.getPaidAmount(), c.getPatientResponsibility(),
                    c.getPayerClaimControlNumber(), c.getRejectionReason(), c.getLines().stream().map(LineResponse::from).toList());
        }
    }
}
