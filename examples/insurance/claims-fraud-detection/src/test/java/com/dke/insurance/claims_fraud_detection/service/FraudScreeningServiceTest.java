package com.dke.insurance.claims_fraud_detection.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.dke.insurance.claims_fraud_detection.domain.FraudEvent;
import com.dke.insurance.claims_fraud_detection.domain.FraudScreening;
import com.dke.insurance.claims_fraud_detection.domain.Indicator;
import com.dke.insurance.claims_fraud_detection.domain.RuleViolationException;
import com.dke.insurance.claims_fraud_detection.domain.ScreeningStatus;
import com.dke.insurance.claims_fraud_detection.integration.StubAnomalyModelClient;
import com.dke.insurance.claims_fraud_detection.repository.FraudScreeningRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Plain unit test: no Spring context, repository mocked. */
class FraudScreeningServiceTest {

    private final FraudScreeningRepository repository = mock(FraudScreeningRepository.class);
    private final List<Object> published = new ArrayList<>();
    private final FraudScreeningService service = new FraudScreeningService(
            repository, new FraudScorer(repository, new StubAnomalyModelClient()), published::add);

    @BeforeEach
    void saveReturnsItsArgument() {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    /** Loss 12 days after inception, so EARLY_LOSS (25) always applies. */
    private static ClaimFacts facts(int version, String amount, int recentClaims) {
        return new ClaimFacts("CLM-1", version, "C-1", "acct-1", LocalDate.of(2026, 11, 20),
                LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 4),
                new BigDecimal(amount), new BigDecimal("10000"), recentClaims);
    }

    private void accountIsShared(boolean shared) {
        when(repository.existsByPayoutAccountTokenAndClaimantIdNot("acct-1", "C-1")).thenReturn(shared);
    }

    private FraudScreening screenAndRemember(ClaimFacts facts) {
        FraudScreening screening = service.screen(facts).screening();
        when(repository.findByClaimNumber("CLM-1")).thenReturn(Optional.of(screening));
        when(repository.findById(1L)).thenReturn(Optional.of(screening));
        return screening;
    }

    @Test
    void scoreJustBelowThresholdIsClearedAndAtThresholdIsReferred() {
        assertThat(service.screen(facts(1, "1000", 0)).screening().getStatus()).isEqualTo(ScreeningStatus.CLEARED);

        // 25 early loss + 15 frequent claims + 20 model anomaly = exactly 60
        FraudScreening referred = service.screen(facts(1, "8000", 3)).screening();
        assertThat(referred.getScore()).isEqualTo(FraudScreeningService.REFERRAL_THRESHOLD);
        assertThat(referred.getStatus()).isEqualTo(ScreeningStatus.REFERRED);
    }

    @Test
    void lowerScoreOnNewVersionDoesNotCloseAnOpenReferral() {
        accountIsShared(true);
        FraudScreening screening = screenAndRemember(facts(1, "1000", 0));
        accountIsShared(false);

        service.screen(facts(2, "1000", 0));

        assertThat(screening.getScore()).isEqualTo(25);
        assertThat(screening.getStatus()).isEqualTo(ScreeningStatus.REFERRED);
    }

    @Test
    void clearedCaseIsReferredAgainOnlyForNewIndicators() {
        accountIsShared(true);
        FraudScreening screening = screenAndRemember(facts(1, "1000", 0));
        service.assign(1L, "siu-04");
        service.close(1L, false, "siu-04", null, "Joint account held by spouses");

        service.screen(facts(2, "1200", 0));
        assertThat(screening.getStatus()).isEqualTo(ScreeningStatus.CLEARED);

        service.screen(facts(3, "9500", 0));
        assertThat(screening.getIndicators()).contains(Indicator.MODEL_ANOMALY);
        assertThat(screening.getStatus()).isEqualTo(ScreeningStatus.REFERRED);
        assertThat(published).filteredOn(FraudEvent.ClaimReferred.class::isInstance).hasSize(2);
    }

    @Test
    void replayPublishesNothingAndOlderVersionIsRejected() {
        screenAndRemember(facts(2, "1000", 0));
        int before = published.size();

        assertThat(service.screen(facts(2, "1000", 0)).created()).isFalse();
        assertThat(published).hasSize(before);
        assertThatThrownBy(() -> service.screen(facts(1, "1000", 0)))
                .isInstanceOf(RuleViolationException.class)
                .extracting("code").isEqualTo("STALE_CLAIM_VERSION");
    }

    @Test
    void confirmingFraudNeedsEvidenceAndADifferentApprover() {
        accountIsShared(true);
        FraudScreening screening = screenAndRemember(facts(1, "1000", 0));
        service.assign(1L, "siu-04");

        assertThatThrownBy(() -> service.close(1L, true, "siu-04", "siu-09", " "))
                .extracting("code").isEqualTo("EVIDENCE_REQUIRED");
        assertThatThrownBy(() -> service.close(1L, true, "siu-04", "siu-04", "Report 7"))
                .extracting("code").isEqualTo("SECOND_APPROVER_REQUIRED");
        assertThatThrownBy(() -> service.close(1L, true, "siu-05", "siu-09", "Report 7"))
                .extracting("code").isEqualTo("NOT_ASSIGNED_INVESTIGATOR");
        assertThat(screening.getStatus()).isEqualTo(ScreeningStatus.UNDER_INVESTIGATION);
    }
}
