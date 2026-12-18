package com.dke.healthcare.prior_authorization.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PriorAuthRulesTest {

    private static final Instant NOW = Instant.parse("2026-12-18T10:00:00Z");
    private final CoveragePolicy mri = new CoveragePolicy("70551", "MRI brain", true, 1, "G40,G43,R51");

    private PriorAuthRequest newRequest(Urgency urgency) {
        return PriorAuthRequest.submit(UUID.fromString("abcdef12-0000-4000-8000-000000000000"), "k-1", "M-1001",
                "1234567893", "70551", "G43.909", 1, LocalDate.of(2027, 1, 10), urgency, NOW);
    }

    @Test
    void autoApprovesOnlyWhenDiagnosisAndUnitsMeetCriteria() {
        assertThat(mri.meetsAutoApprovalCriteria("G43.909", 1)).isTrue();
        assertThat(mri.meetsAutoApprovalCriteria("g43909", 1)).isTrue();
        assertThat(mri.meetsAutoApprovalCriteria("R42", 1)).isFalse();     // diagnosis not in criteria
        assertThat(mri.meetsAutoApprovalCriteria("G43.909", 2)).isFalse(); // too many units
    }

    @Test
    void decisionDeadlineFollowsUrgency() {
        assertThat(newRequest(Urgency.STANDARD).getDecisionDueAt()).isEqualTo(NOW.plus(Duration.ofDays(7)));
        assertThat(newRequest(Urgency.EXPEDITED).getDecisionDueAt()).isEqualTo(NOW.plus(Duration.ofHours(72)));
    }

    @Test
    void automationCannotDenyAndDenialNeedsReviewerAndReason() {
        PriorAuthRequest submitted = newRequest(Urgency.STANDARD);
        assertThatThrownBy(() -> submitted.deny("dr-lee", "Not medically necessary", NOW))
                .isInstanceOf(RuleViolationException.class).hasMessageContaining("SUBMITTED to DENIED");

        PriorAuthRequest pended = newRequest(Urgency.STANDARD);
        pended.pend("needs review");
        assertThatThrownBy(() -> pended.deny("dr-lee", " ", NOW))
                .isInstanceOf(RuleViolationException.class).hasMessageContaining("specific reason");

        pended.deny("dr-lee", "Conservative therapy not documented", NOW);
        assertThat(pended.getStatus()).isEqualTo(AuthStatus.DENIED);
    }

    @Test
    void finalDecisionsCannotChangeAndApprovalIssuesAuthNumber() {
        PriorAuthRequest r = newRequest(Urgency.STANDARD);
        r.approve("auto-adjudication", "Meets criteria", NOW);
        assertThat(r.getAuthorizationNumber()).isEqualTo("AUTH-ABCDEF12");
        assertThatThrownBy(() -> r.pend("again"))
                .isInstanceOf(RuleViolationException.class).hasMessageContaining("APPROVED to PENDED");
    }

    @Test
    void lateDecisionIsFlagged() {
        PriorAuthRequest r = newRequest(Urgency.EXPEDITED);
        r.pend("needs review");
        r.approve("dr-lee", "Approved on review", NOW.plus(Duration.ofHours(80)));
        assertThat(r.decidedLate()).isTrue();
    }
}
