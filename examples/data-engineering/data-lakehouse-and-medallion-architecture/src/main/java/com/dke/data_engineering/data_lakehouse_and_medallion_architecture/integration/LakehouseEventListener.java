package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.integration;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.BronzeIngested;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.GoldPublished;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.PipelineRunFailed;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.SilverRefined;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for Kafka consumers of the lakehouse.* topics (BI cache refresh, data-ops alerting). */
@Component
public class LakehouseEventListener {

    private static final Logger log = LoggerFactory.getLogger(LakehouseEventListener.class);

    @EventListener
    public void onBronze(BronzeIngested e) {
        log.info("[lakehouse.bronze.ingested] run={} batch={} rows={}", e.runId(), e.batchId(), e.rows());
    }

    @EventListener
    public void onSilver(SilverRefined e) {
        log.info("[lakehouse.silver.refined] run={} valid={} rejected={}", e.runId(), e.validRows(), e.rejectedRows());
    }

    @EventListener
    public void onGold(GoldPublished e) {
        log.info("[lakehouse.gold.published] run={} dates={} rows={} -> refresh revenue dashboard",
                e.runId(), e.businessDates(), e.goldRows());
    }

    @EventListener
    public void onFailed(PipelineRunFailed e) {
        log.warn("[lakehouse.run.failed] run={} batch={} reason={} -> page data on-call", e.runId(), e.batchId(), e.reason());
    }
}
