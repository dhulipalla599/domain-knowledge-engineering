package com.dke.capital_markets.market_data_distribution.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class FeedLineTest {

    private final FeedLine line = new FeedLine("ACME", "NORTHX", 15);

    @Test
    void onlyTheNextSequenceIsApplied() {
        line.advanceTo(1);
        line.advanceTo(2);
        assertThat(line.classify(2)).isEqualTo(IngestOutcome.DUPLICATE);
        assertThat(line.classify(3)).isEqualTo(IngestOutcome.APPLIED);
        assertThat(line.classify(4)).isEqualTo(IngestOutcome.BUFFERED);
        assertThatThrownBy(() -> line.advanceTo(4)).isInstanceOf(IllegalStateException.class);
        assertThat(line.getLastSeqNo()).isEqualTo(2);
    }

    @Test
    void aGappedLineMustRecoverBeforeItCloses() {
        line.moveTo(LineStatus.GAPPED);
        assertThatThrownBy(() -> line.moveTo(LineStatus.CLOSED))
                .hasMessage("feed line ACME cannot move from GAPPED to CLOSED");
        assertThat(line.moveTo(LineStatus.LIVE)).isTrue();
        assertThat(line.moveTo(LineStatus.LIVE)).isFalse();
        line.moveTo(LineStatus.CLOSED);
        assertThatThrownBy(() -> line.moveTo(LineStatus.LIVE)).isInstanceOf(IllegalStateException.class);
    }
}
