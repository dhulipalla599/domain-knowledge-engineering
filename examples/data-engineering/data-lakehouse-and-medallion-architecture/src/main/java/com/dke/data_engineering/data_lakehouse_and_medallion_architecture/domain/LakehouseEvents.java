package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain;

import java.time.LocalDate;
import java.util.List;

/** Domain events; each record stands in for one Kafka topic. */
public final class LakehouseEvents {

    private LakehouseEvents() {
    }

    /** Topic lakehouse.bronze.ingested */
    public record BronzeIngested(Long runId, String batchId, int rows) {
    }

    /** Topic lakehouse.silver.refined */
    public record SilverRefined(Long runId, String batchId, int validRows, int rejectedRows) {
    }

    /** Topic lakehouse.gold.published */
    public record GoldPublished(Long runId, String batchId, List<LocalDate> businessDates, int goldRows) {
    }

    /** Topic lakehouse.run.failed */
    public record PipelineRunFailed(Long runId, String batchId, String reason) {
    }
}
