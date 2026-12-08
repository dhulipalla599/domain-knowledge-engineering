package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.api;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.BronzeRecord;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.GoldDailyStoreSales;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.PipelineRun;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.RunStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Request and response records for the pipeline API. */
public final class PipelineDtos {

    private PipelineDtos() {
    }

    public record RunRequest(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,64}", message = "must be 3-64 letters, digits, '.', '_' or '-'")
            String batchId,
            @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]+\\.csv", message = "must be a plain .csv file name")
            String sourceFile) {
    }

    public record RunResponse(Long id, String batchId, String sourceFile, RunStatus status,
                              int bronzeRows, int silverRows, int rejectedRows, int goldRows,
                              String failureReason, Instant startedAt, Instant finishedAt) {
        static RunResponse from(PipelineRun r) {
            return new RunResponse(r.getId(), r.getBatchId(), r.getSourceFile(), r.getStatus(),
                    r.getBronzeRows(), r.getSilverRows(), r.getRejectedRows(), r.getGoldRows(),
                    r.getFailureReason(), r.getStartedAt(), r.getFinishedAt());
        }
    }

    public record RejectedRowResponse(int lineNo, String rawLine, String reason) {
        static RejectedRowResponse from(BronzeRecord b) {
            return new RejectedRowResponse(b.getLineNo(), b.getRawLine(), b.getRejectReason());
        }
    }

    public record GoldRowResponse(LocalDate businessDate, String storeId, BigDecimal netRevenue,
                                  long unitsSold, long orderLines, Long refreshedByRunId) {
        static GoldRowResponse from(GoldDailyStoreSales g) {
            return new GoldRowResponse(g.getBusinessDate(), g.getStoreId(), g.getNetRevenue(),
                    g.getUnitsSold(), g.getOrderLines(), g.getRefreshedByRunId());
        }
    }
}
