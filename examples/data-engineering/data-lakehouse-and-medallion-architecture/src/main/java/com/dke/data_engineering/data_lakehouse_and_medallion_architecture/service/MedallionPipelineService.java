package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.BronzeRecord;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.GoldDailyStoreSales;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.BronzeIngested;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.GoldPublished;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.PipelineRunFailed;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.LakehouseEvents.SilverRefined;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.PipelineRun;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.SilverSale;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.integration.LandingZone;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository.BronzeRecordRepository;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository.GoldDailyStoreSalesRepository;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository.PipelineRunRepository;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository.SilverSaleRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.TreeSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Runs one batch through Bronze -> Silver -> Gold and records the run metrics. */
@Service
public class MedallionPipelineService {

    private final PipelineRunRepository runs;
    private final BronzeRecordRepository bronzeRepo;
    private final SilverSaleRepository silverRepo;
    private final GoldDailyStoreSalesRepository goldRepo;
    private final LandingZone landingZone;
    private final SilverRefiner refiner;
    private final ApplicationEventPublisher events;
    private final Clock clock;
    private final double maxRejectRate;

    public MedallionPipelineService(PipelineRunRepository runs, BronzeRecordRepository bronzeRepo,
                                    SilverSaleRepository silverRepo, GoldDailyStoreSalesRepository goldRepo,
                                    LandingZone landingZone, SilverRefiner refiner,
                                    ApplicationEventPublisher events, Clock clock,
                                    @Value("${lakehouse.quality.max-reject-rate}") double maxRejectRate) {
        this.runs = runs;
        this.bronzeRepo = bronzeRepo;
        this.silverRepo = silverRepo;
        this.goldRepo = goldRepo;
        this.landingZone = landingZone;
        this.refiner = refiner;
        this.events = events;
        this.clock = clock;
        this.maxRejectRate = maxRejectRate;
    }

    /** Failed runs are committed (noRollbackFor) so Bronze and the metrics survive for replay. */
    @Transactional(noRollbackFor = LakehouseException.class)
    public PipelineRun runBatch(String batchId, String sourceFile) {
        runs.findByBatchId(batchId).ifPresent(existing -> {
            throw new LakehouseException(HttpStatus.CONFLICT,
                    "Batch " + batchId + " was already ingested by run " + existing.getId());
        });
        List<String> lines = landingZone.readLines(sourceFile);
        Instant now = clock.instant();
        PipelineRun run = runs.save(PipelineRun.start(batchId, sourceFile, now));

        // Bronze: land every line exactly as received, before any parsing.
        List<BronzeRecord> bronze = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            bronze.add(new BronzeRecord(run.getId(), i + 1, lines.get(i), now));
        }
        bronzeRepo.saveAll(bronze);
        run.bronzeLoaded(bronze.size());
        events.publishEvent(new BronzeIngested(run.getId(), batchId, bronze.size()));

        // Silver: type, validate and de-duplicate by order_line_id (the last line in the file wins).
        Map<String, SilverSale> valid = new LinkedHashMap<>();
        int rejected = 0;
        for (BronzeRecord record : bronze) {
            SilverRefiner.Refined refined = refiner.refine(record.getRawLine(), now);
            if (refined.rejected()) {
                record.reject(refined.rejectReason());
                rejected++;
            } else {
                valid.put(refined.sale().getOrderLineId(), refined.sale().fromRun(run.getId()));
            }
        }

        Optional<String> gateFailure = qualityGate(bronze.size(), rejected, maxRejectRate);
        if (gateFailure.isPresent()) {
            run.fail(gateFailure.get(), rejected, clock.instant());
            events.publishEvent(new PipelineRunFailed(run.getId(), batchId, gateFailure.get()));
            throw new LakehouseException(HttpStatus.UNPROCESSABLE_ENTITY,
                    gateFailure.get() + "; Silver and Gold unchanged (run " + run.getId() + ")");
        }
        silverRepo.saveAll(valid.values()); // upsert: a resent order line replaces the old version
        run.silverLoaded(valid.size(), rejected);
        events.publishEvent(new SilverRefined(run.getId(), batchId, valid.size(), rejected));

        // Gold: rebuild every business date this batch touched, including late-arriving days.
        List<LocalDate> dates = new ArrayList<>(new TreeSet<>(
                valid.values().stream().map(SilverSale::getBusinessDate).toList()));
        int goldRows = 0;
        for (LocalDate date : dates) {
            goldRows += rebuildGold(date, run.getId());
        }
        run.goldPublished(goldRows, clock.instant());
        events.publishEvent(new GoldPublished(run.getId(), batchId, dates, goldRows));
        return run;
    }

    /** Empty batches and batches with too many rejected rows must not reach Silver or Gold. */
    static Optional<String> qualityGate(int totalRows, int rejectedRows, double maxRejectRate) {
        if (totalRows == 0) {
            return Optional.of("Quality gate: source file has no data rows");
        }
        double rate = (double) rejectedRows / totalRows;
        if (rate > maxRejectRate) {
            return Optional.of("Quality gate: %d of %d rows rejected (%.1f%% > %.1f%%)"
                    .formatted(rejectedRows, totalRows, rate * 100, maxRejectRate * 100));
        }
        return Optional.empty();
    }

    /** Overwrites one Gold partition (business date) from Silver, so re-running is idempotent. */
    private int rebuildGold(LocalDate date, Long runId) {
        record Totals(BigDecimal revenue, long units, long lines) {
            Totals add(SilverSale s) {
                return new Totals(revenue.add(s.getAmount()), units + s.getQuantity(), lines + 1);
            }
        }
        Map<String, Totals> byStore = new TreeMap<>();
        for (SilverSale sale : silverRepo.findByBusinessDate(date)) {
            byStore.merge(sale.getStoreId(), new Totals(BigDecimal.ZERO, 0, 0).add(sale),
                    (a, b) -> new Totals(a.revenue().add(b.revenue()), a.units() + b.units(), a.lines() + b.lines()));
        }
        goldRepo.deleteBusinessDate(date);
        byStore.forEach((store, t) -> goldRepo.save(
                new GoldDailyStoreSales(date, store, t.revenue(), t.units(), t.lines(), runId)));
        return byStore.size();
    }

    @Transactional(readOnly = true)
    public PipelineRun getRun(Long id) {
        return runs.findById(id).orElseThrow(() ->
                new LakehouseException(HttpStatus.NOT_FOUND, "Pipeline run " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<PipelineRun> listRuns() {
        return runs.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public List<BronzeRecord> rejectedRows(Long runId) {
        getRun(runId);
        return bronzeRepo.findByRunIdOrderByLineNo(runId).stream()
                .filter(r -> r.getRejectReason() != null).toList();
    }

    @Transactional(readOnly = true)
    public List<GoldDailyStoreSales> goldFor(LocalDate date) {
        return goldRepo.findByBusinessDateOrderByStoreId(date);
    }
}
