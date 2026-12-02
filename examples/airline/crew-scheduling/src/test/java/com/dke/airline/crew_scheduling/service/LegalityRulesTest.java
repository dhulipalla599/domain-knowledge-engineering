package com.dke.airline.crew_scheduling.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.dke.airline.crew_scheduling.domain.CrewMember;
import com.dke.airline.crew_scheduling.domain.CrewRank;
import com.dke.airline.crew_scheduling.domain.Pairing;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LegalityRulesTest {

    private final LegalityRules rules = new LegalityRules();
    private final CrewMember captain = new CrewMember("CPT-1", "Test Captain", CrewRank.CAPTAIN, "BRS", "A320");
    private static final Instant T0 = Instant.parse("2026-12-10T05:00:00Z");

    private static Pairing pairing(String code, Instant report, int dutyHours, int blockMinutes) {
        return new Pairing(code, "BRS", "A320", CrewRank.CAPTAIN, report,
                report.plus(Duration.ofHours(dutyHours)), blockMinutes);
    }

    @Test
    void legalWhenRestIsLongEnough() {
        Pairing first = pairing("P1", T0, 9, 360);
        Pairing next = pairing("P2", T0.plus(Duration.ofHours(19)), 9, 360); // 10h after release
        assertThat(rules.check(captain, next, List.of(first))).isEmpty();
    }

    @Test
    void rejectsShortRestAndOverlap() {
        Pairing first = pairing("P1", T0, 9, 360);
        assertThat(rules.check(captain, pairing("P2", T0.plus(Duration.ofHours(15)), 6, 300), List.of(first)))
                .singleElement().asString().startsWith("MIN_REST");
        assertThat(rules.check(captain, pairing("P3", T0.plus(Duration.ofHours(4)), 6, 300), List.of(first)))
                .singleElement().asString().startsWith("OVERLAP");
    }

    @Test
    void rejectsWrongTypeRating() {
        Pairing widebody = new Pairing("W1", "BRS", "B787", CrewRank.CAPTAIN, T0, T0.plus(Duration.ofHours(12)), 600);
        assertThat(rules.check(captain, widebody, List.of()))
                .singleElement().asString().startsWith("NOT_QUALIFIED");
    }

    @Test
    void rejectsWhenRollingFlightTimeLimitIsExceeded() {
        List<Pairing> rostered = new ArrayList<>();
        for (int day = 0; day < 14; day++) { // 14 x 7h = 98h block
            rostered.add(pairing("D" + day, T0.plus(Duration.ofDays(day)), 9, 420));
        }
        Pairing extra = pairing("X", T0.plus(Duration.ofDays(14)), 9, 180); // +3h = 101h
        assertThat(rules.check(captain, extra, rostered))
                .singleElement().asString().startsWith("FLIGHT_TIME_LIMIT");
    }
}
