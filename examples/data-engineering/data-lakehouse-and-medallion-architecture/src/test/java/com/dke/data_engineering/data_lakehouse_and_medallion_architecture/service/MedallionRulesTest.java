package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.PipelineRun;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.RunStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class MedallionRulesTest {

    private static final Instant NOW = Instant.parse("2026-12-08T02:30:00Z");
    private final SilverRefiner refiner = new SilverRefiner();

    @Test
    void refinesValidLineAndDerivesAmountAndBusinessDate() {
        var refined = refiner.refine("OL-1,ST-101,SKU-GLOVE-M,2,12.50,USD,2026-12-07T23:59:00Z", NOW);

        assertThat(refined.rejected()).isFalse();
        assertThat(refined.sale().getAmount()).isEqualByComparingTo(new BigDecimal("25.00"));
        assertThat(refined.sale().getBusinessDate()).isEqualTo(LocalDate.of(2026, 12, 7));
    }

    @Test
    void keepsReturnsAsNegativeAmounts() {
        var refined = refiner.refine("OL-2,ST-101,SKU-HOSE-25,-1,34.00,USD,2026-12-07T13:00:00Z", NOW);

        assertThat(refined.sale().getAmount()).isEqualByComparingTo(new BigDecimal("-34.00"));
    }

    @Test
    void rejectsBadLinesWithAReasonCode() {
        assertThat(refiner.refine("OL-3,ST-101,SKU,two,1.00,USD,2026-12-07T10:00:00Z", NOW).rejectReason()).isEqualTo("BAD_QUANTITY");
        assertThat(refiner.refine("OL-3,ST-101,SKU,0,1.00,USD,2026-12-07T10:00:00Z", NOW).rejectReason()).isEqualTo("BAD_QUANTITY");
        assertThat(refiner.refine("OL-3,ST-101,SKU,1,1.005,USD,2026-12-07T10:00:00Z", NOW).rejectReason()).isEqualTo("BAD_PRICE");
        assertThat(refiner.refine(",ST-101,SKU,1,1.00,USD,2026-12-07T10:00:00Z", NOW).rejectReason()).isEqualTo("MISSING_KEY_FIELD");
        assertThat(refiner.refine("OL-3,ST-101,SKU,1,1.00,EUR,2026-12-07T10:00:00Z", NOW).rejectReason()).isEqualTo("UNSUPPORTED_CURRENCY");
        assertThat(refiner.refine("OL-3,ST-101,SKU,1,1.00,USD,2099-01-01T00:00:00Z", NOW).rejectReason()).isEqualTo("FUTURE_TIMESTAMP");
        assertThat(refiner.refine("OL-3,ST-101,SKU,1,1.00,USD", NOW).rejectReason()).isEqualTo("WRONG_COLUMN_COUNT");
    }

    @Test
    void qualityGateBlocksEmptyAndDirtyBatches() {
        assertThat(MedallionPipelineService.qualityGate(12, 1, 0.10)).isEmpty();
        assertThat(MedallionPipelineService.qualityGate(10, 1, 0.10)).isEmpty();
        assertThat(MedallionPipelineService.qualityGate(8, 3, 0.10))
                .hasValue("Quality gate: 3 of 8 rows rejected (37.5% > 10.0%)");
        assertThat(MedallionPipelineService.qualityGate(0, 0, 0.10)).isPresent();
    }

    @Test
    void runCannotSkipALayerOrLeaveATerminalState() {
        PipelineRun run = PipelineRun.start("b-1", "f.csv", NOW);

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> run.goldPublished(1, NOW))
                .isInstanceOf(IllegalStateException.class);
        run.fail("x", 0, NOW);
        assertThat(run.getStatus()).isEqualTo(RunStatus.FAILED);
        assertThat(RunStatus.FAILED.canTransitionTo(RunStatus.STARTED)).isFalse();
    }
}
