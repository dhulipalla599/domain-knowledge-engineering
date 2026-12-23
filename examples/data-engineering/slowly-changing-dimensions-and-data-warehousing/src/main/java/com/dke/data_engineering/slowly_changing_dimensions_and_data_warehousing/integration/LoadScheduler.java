package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service.WarehouseLoadService;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Loads yesterday's extract every night. Off by default; set warehouse.schedule.enabled=true. */
@Component
@EnableScheduling
@ConditionalOnProperty("warehouse.schedule.enabled")
public class LoadScheduler {

    private static final String ZONE = "Europe/London";

    private final WarehouseLoadService loads;

    public LoadScheduler(WarehouseLoadService loads) {
        this.loads = loads;
    }

    @Scheduled(cron = "${warehouse.schedule.cron}", zone = ZONE)
    public void loadYesterday() {
        loads.load(LocalDate.now(ZoneId.of(ZONE)).minusDays(1));
    }
}
