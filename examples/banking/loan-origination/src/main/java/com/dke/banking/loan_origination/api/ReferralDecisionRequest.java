package com.dke.banking.loan_origination.api;

import jakarta.validation.constraints.NotBlank;

/** An underwriter's manual decision on a REFERRED application. */
public record ReferralDecisionRequest(boolean approve, @NotBlank String note) {
}
