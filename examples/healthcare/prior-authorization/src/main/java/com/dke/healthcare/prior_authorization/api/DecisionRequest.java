package com.dke.healthcare.prior_authorization.api;

import com.dke.healthcare.prior_authorization.domain.AuthStatus;
import jakarta.validation.constraints.NotNull;

/** A clinical reviewer's determination on a pended request. */
public record DecisionRequest(@NotNull AuthStatus outcome, String reviewerId, String reason) {
}
