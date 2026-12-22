package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain;

import java.time.LocalDate;

/** Domain events. Each record stands in for one Kafka topic. */
public final class WarehouseEvents {

    private WarehouseEvents() {
    }

    /** Topic dw.customer.versioned */
    public record CustomerVersioned(String customerId, Long previousKey, Long customerKey, LocalDate validFrom) {
    }

    /** Topic dw.customer.inferred */
    public record CustomerInferred(String customerId, Long customerKey) {
    }

    /** Topic dw.load.completed */
    public record LoadCompleted(Long runId, LocalDate businessDate, int salesLoaded) {
    }
}
