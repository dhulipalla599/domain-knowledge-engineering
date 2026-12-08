package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.integration;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service.LakehouseException;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service.MedallionPipelineService;
import java.time.Clock;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Nightly batch trigger. Off by default: set lakehouse.schedule.enabled=true. */
@Component
@EnableScheduling
@ConditionalOnProperty(name = "lakehouse.schedule.enabled", havingValue = "true")
public class NightlyIngestScheduler {

    private static final Logger log = LoggerFactory.getLogger(NightlyIngestScheduler.class);
    private final MedallionPipelineService pipeline;
    private final Clock clock;
    private final String sourceFile;

    public NightlyIngestScheduler(MedallionPipelineService pipeline, Clock clock,
                                  @Value("${lakehouse.schedule.source-file}") String sourceFile) {
        this.pipeline = pipeline;
        this.clock = clock;
        this.sourceFile = sourceFile;
    }

    @Scheduled(cron = "${lakehouse.schedule.cron}")
    public void ingestNightly() {
        String batchId = "nightly-" + LocalDate.now(clock);
        try {
            log.info("Scheduled batch {} ended {}", batchId, pipeline.runBatch(batchId, sourceFile).getStatus());
        } catch (LakehouseException e) {
            log.warn("Scheduled batch {} not published: {}", batchId, e.getMessage());
        }
    }
}
