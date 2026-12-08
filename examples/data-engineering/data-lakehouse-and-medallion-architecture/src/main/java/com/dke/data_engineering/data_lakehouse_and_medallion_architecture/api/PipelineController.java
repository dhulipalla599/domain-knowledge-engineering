package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.api;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.api.PipelineDtos.GoldRowResponse;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.api.PipelineDtos.RejectedRowResponse;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.api.PipelineDtos.RunRequest;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.api.PipelineDtos.RunResponse;
import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.service.MedallionPipelineService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PipelineController {

    private final MedallionPipelineService pipeline;

    public PipelineController(MedallionPipelineService pipeline) {
        this.pipeline = pipeline;
    }

    @PostMapping("/pipeline/runs")
    @ResponseStatus(HttpStatus.CREATED)
    public RunResponse runBatch(@Valid @RequestBody RunRequest request) {
        return RunResponse.from(pipeline.runBatch(request.batchId(), request.sourceFile()));
    }

    @GetMapping("/pipeline/runs")
    public List<RunResponse> listRuns() {
        return pipeline.listRuns().stream().map(RunResponse::from).toList();
    }

    @GetMapping("/pipeline/runs/{id}")
    public RunResponse getRun(@PathVariable Long id) {
        return RunResponse.from(pipeline.getRun(id));
    }

    @GetMapping("/pipeline/runs/{id}/rejects")
    public List<RejectedRowResponse> rejects(@PathVariable Long id) {
        return pipeline.rejectedRows(id).stream().map(RejectedRowResponse::from).toList();
    }

    @GetMapping("/gold/daily-store-sales")
    public List<GoldRowResponse> gold(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return pipeline.goldFor(date).stream().map(GoldRowResponse::from).toList();
    }
}
