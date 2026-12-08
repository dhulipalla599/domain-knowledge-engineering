package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** Bronze: the source line exactly as received, append-only, plus ingestion metadata. */
@Entity
@Table(name = "bronze_sales_record")
public class BronzeRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long runId;

    @Column(nullable = false)
    private int lineNo;

    @Column(nullable = false, length = 1000)
    private String rawLine;

    @Column(nullable = false)
    private Instant ingestedAt;

    private String rejectReason;

    protected BronzeRecord() {
    }

    public BronzeRecord(Long runId, int lineNo, String rawLine, Instant ingestedAt) {
        this.runId = runId;
        this.lineNo = lineNo;
        this.rawLine = rawLine;
        this.ingestedAt = ingestedAt;
    }

    public void reject(String reason) {
        this.rejectReason = reason;
    }

    public Long getId() { return id; }
    public Long getRunId() { return runId; }
    public int getLineNo() { return lineNo; }
    public String getRawLine() { return rawLine; }
    public String getRejectReason() { return rejectReason; }
}
