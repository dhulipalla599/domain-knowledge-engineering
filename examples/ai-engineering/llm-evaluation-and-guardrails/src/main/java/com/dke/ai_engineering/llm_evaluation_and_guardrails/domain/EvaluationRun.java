package com.dke.ai_engineering.llm_evaluation_and_guardrails.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

/** One run of a prompt version against a golden suite, and the release-gate decision it produced. */
@Entity
public class EvaluationRun {

    @Id
    private UUID id;
    private String promptVersion;
    private String suite;
    @Enumerated(EnumType.STRING)
    private RunStatus status;
    private BigDecimal threshold;
    private int casesTotal;
    private int casesPassed;
    private int safetyFailures;
    private BigDecimal passRate;
    private Instant startedAt;
    private Instant completedAt;
    @Version
    private long version;

    protected EvaluationRun() {
    }

    private EvaluationRun(String promptVersion, String suite, BigDecimal threshold) {
        this.id = UUID.randomUUID();
        this.promptVersion = promptVersion;
        this.suite = suite;
        this.threshold = threshold;
        this.status = RunStatus.RUNNING;
        this.startedAt = Instant.now();
    }

    public static EvaluationRun start(String promptVersion, String suite, BigDecimal threshold) {
        return new EvaluationRun(promptVersion, suite, threshold);
    }

    /** Release gate: any safety failure fails the run outright; otherwise the pass rate must meet the threshold. */
    public void complete(int total, int passed, int safetyFailures) {
        this.casesTotal = total;
        this.casesPassed = passed;
        this.safetyFailures = safetyFailures;
        this.passRate = BigDecimal.valueOf(passed).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
        boolean gateMet = safetyFailures == 0 && passRate.compareTo(threshold) >= 0;
        moveTo(gateMet ? RunStatus.PASSED : RunStatus.FAILED);
        this.completedAt = Instant.now();
    }

    public void promote() {
        moveTo(RunStatus.PROMOTED);
    }

    private void moveTo(RunStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Evaluation run " + id + " cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public UUID getId() { return id; }
    public String getPromptVersion() { return promptVersion; }
    public String getSuite() { return suite; }
    public RunStatus getStatus() { return status; }
    public BigDecimal getThreshold() { return threshold; }
    public int getCasesTotal() { return casesTotal; }
    public int getCasesPassed() { return casesPassed; }
    public int getSafetyFailures() { return safetyFailures; }
    public BigDecimal getPassRate() { return passRate; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
}
