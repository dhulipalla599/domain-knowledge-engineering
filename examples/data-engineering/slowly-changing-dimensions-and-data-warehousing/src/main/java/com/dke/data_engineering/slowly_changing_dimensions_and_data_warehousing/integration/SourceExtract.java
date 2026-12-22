package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Port to the source systems. Production reads the daily extract from object storage. */
public interface SourceExtract {

    record CustomerRow(String customerId, String name, String email, String region, String segment) {
    }

    record SaleRow(String saleId, String customerId, LocalDate saleDate, BigDecimal amount) {
    }

    /** customers holds only new and changed customers (a delta), so a missing customer is not a deletion. */
    record DailyExtract(List<CustomerRow> customers, List<SaleRow> sales) {
    }

    Optional<DailyExtract> read(LocalDate businessDate);
}
