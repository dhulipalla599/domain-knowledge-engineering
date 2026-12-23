package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.CustomerVersion;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.LoadRun;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.SaleFact;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.WarehouseEvents.LoadCompleted;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration.SourceExtract;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration.SourceExtract.CustomerRow;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration.SourceExtract.DailyExtract;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration.SourceExtract.SaleRow;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.LoadRunRepository;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.SaleFactRepository;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service.DimensionService.Change;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Runs one daily load: dimension first, then facts, in a single transaction. */
@Service
public class WarehouseLoadService {

    private final SourceExtract source;
    private final DimensionService dimension;
    private final SaleFactRepository sales;
    private final LoadRunRepository runs;
    private final ApplicationEventPublisher events;

    public WarehouseLoadService(SourceExtract source, DimensionService dimension, SaleFactRepository sales,
                                LoadRunRepository runs, ApplicationEventPublisher events) {
        this.source = source;
        this.dimension = dimension;
        this.sales = sales;
        this.runs = runs;
        this.events = events;
    }

    @Transactional
    public LoadRun load(LocalDate businessDate) {
        requireNextInOrder(businessDate);
        DailyExtract extract = source.read(businessDate)
                .orElseThrow(() -> new WarehouseException(HttpStatus.NOT_FOUND, "No extract for " + businessDate));
        requireValid(extract, businessDate);

        // Flushed at once so the unique business_date stops a concurrent load of the same day.
        LoadRun run = runs.saveAndFlush(new LoadRun(businessDate, Instant.now()));
        loadCustomers(run, extract.customers());
        loadSales(run, extract.sales());
        events.publishEvent(new LoadCompleted(run.getId(), businessDate, run.getSalesLoaded()));
        return run;
    }

    private void requireNextInOrder(LocalDate businessDate) {
        if (runs.existsByBusinessDate(businessDate)) {
            throw new WarehouseException(HttpStatus.CONFLICT, businessDate + " is already loaded");
        }
        runs.findTopByOrderByBusinessDateDesc().map(last -> last.getBusinessDate().plusDays(1))
                .filter(expected -> !expected.equals(businessDate))
                .ifPresent(expected -> {
                    throw new WarehouseException(HttpStatus.CONFLICT,
                            "Loads must run in date order: expected " + expected + " but got " + businessDate);
                });
    }

    private void requireValid(DailyExtract extract, LocalDate businessDate) {
        Set<String> seen = new HashSet<>();
        for (CustomerRow row : extract.customers()) {
            if (!seen.add(row.customerId())) {
                throw new WarehouseException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Customer " + row.customerId() + " appears more than once in the " + businessDate + " extract");
            }
        }
        for (SaleRow row : extract.sales()) {
            if (row.saleDate().isAfter(businessDate)) {
                throw new WarehouseException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Sale " + row.saleId() + " is dated " + row.saleDate() + ", after the business date");
            }
        }
    }

    private void loadCustomers(LoadRun run, List<CustomerRow> rows) {
        Map<Change, Integer> counts = new EnumMap<>(Change.class);
        rows.forEach(row -> counts.merge(dimension.apply(row, run.getBusinessDate()), 1, Integer::sum));
        run.recordCustomers(counts.getOrDefault(Change.INSERTED, 0), counts.getOrDefault(Change.VERSIONED, 0),
                counts.getOrDefault(Change.CORRECTED, 0), counts.getOrDefault(Change.COMPLETED, 0));
    }

    private void loadSales(LoadRun run, List<SaleRow> rows) {
        int loaded = 0;
        int skipped = 0;
        Set<String> placeholders = new HashSet<>();
        for (SaleRow row : rows) {
            if (sales.existsById(row.saleId())) { // redelivered sale: counting it twice would inflate revenue
                skipped++;
                continue;
            }
            CustomerVersion version = dimension.resolve(row.customerId(), row.saleDate());
            if (version.isInferred()) {
                placeholders.add(row.customerId());
            }
            sales.save(new SaleFact(row.saleId(), version.getCustomerKey(), row.saleDate(), row.amount(), run.getId()));
            loaded++;
        }
        run.recordSales(loaded, skipped, placeholders.size());
    }
}
