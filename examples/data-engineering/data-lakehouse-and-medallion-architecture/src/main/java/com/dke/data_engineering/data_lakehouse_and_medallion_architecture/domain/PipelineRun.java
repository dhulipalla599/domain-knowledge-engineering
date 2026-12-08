package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** One batch moving through Bronze, Silver and Gold; also the run-metrics record. */
@Entity
@Table(name = "pipeline_run")
public class PipelineRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String batchId;

    @Column(nullable = false)
    private String sourceFile;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RunStatus status;

    private int bronzeRows;
    private int silverRows;
    private int rejectedRows;
    private int goldRows;
    private String failureReason;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant finishedAt;

    protected PipelineRun() {
    }

    public static PipelineRun start(String batchId, String sourceFile, Instant now) {
        PipelineRun run = new PipelineRun();
        run.batchId = batchId;
        run.sourceFile = sourceFile;
        run.status = RunStatus.STARTED;
        run.startedAt = now;
        return run;
    }

    public void bronzeLoaded(int rows) {
        moveTo(RunStatus.BRONZE_LOADED);
        this.bronzeRows = rows;
    }

    public void silverLoaded(int rows, int rejected) {
        moveTo(RunStatus.SILVER_LOADED);
        this.silverRows = rows;
        this.rejectedRows = rejected;
    }

    public void goldPublished(int rows, Instant now) {
        moveTo(RunStatus.GOLD_PUBLISHED);
        this.goldRows = rows;
        this.finishedAt = now;
    }

    public void fail(String reason, int rejected, Instant now) {
        moveTo(RunStatus.FAILED);
        this.rejectedRows = rejected;
        this.failureReason = reason;
        this.finishedAt = now;
    }

    private void moveTo(RunStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException("Run " + batchId + " cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public Long getId() { return id; }
    public String getBatchId() { return batchId; }
    public String getSourceFile() { return sourceFile; }
    public RunStatus getStatus() { return status; }
    public int getBronzeRows() { return bronzeRows; }
    public int getSilverRows() { return silverRows; }
    public int getRejectedRows() { return rejectedRows; }
    public int getGoldRows() { return goldRows; }
    public String getFailureReason() { return failureReason; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
}
