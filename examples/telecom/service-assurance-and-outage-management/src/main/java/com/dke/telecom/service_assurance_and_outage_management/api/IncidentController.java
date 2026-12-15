package com.dke.telecom.service_assurance_and_outage_management.api;

import com.dke.telecom.service_assurance_and_outage_management.api.IncidentActionRequests.AcknowledgeRequest;
import com.dke.telecom.service_assurance_and_outage_management.api.IncidentActionRequests.RestoreRequest;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentStatus;
import com.dke.telecom.service_assurance_and_outage_management.service.AssuranceService;
import com.dke.telecom.service_assurance_and_outage_management.service.AssuranceService.IngestResult;
import com.dke.telecom.service_assurance_and_outage_management.service.IncidentPolicy.Correlation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class IncidentController {

    private final AssuranceService service;

    public IncidentController(AssuranceService service) {
        this.service = service;
    }

    /** 201 when the alarm was stored (new, correlated or reopened); 200 when it is a duplicate. */
    @PostMapping("/alarms")
    public ResponseEntity<AlarmIngestResponse> ingest(@Valid @RequestBody AlarmRequest req) {
        IngestResult result = service.ingestAlarm(req.sourceAlarmId(), req.siteId(), req.alarmType(),
                req.severity(), req.raisedAt());
        HttpStatus status = result.correlation() == Correlation.DUPLICATE ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(AlarmIngestResponse.from(result));
    }

    @GetMapping("/incidents")
    public List<IncidentResponse> list(@RequestParam(required = false) IncidentStatus status) {
        return service.list(status).stream().map(IncidentResponse::from).toList();
    }

    @GetMapping("/incidents/{id}")
    public IncidentResponse get(@PathVariable Long id) {
        return IncidentResponse.from(service.get(id));
    }

    @PostMapping("/incidents/{id}/acknowledge")
    public IncidentResponse acknowledge(@PathVariable Long id, @Valid @RequestBody AcknowledgeRequest req) {
        return IncidentResponse.from(service.acknowledge(id, req.assignee()));
    }

    @PostMapping("/incidents/{id}/restore")
    public IncidentResponse restore(@PathVariable Long id, @RequestBody RestoreRequest req) {
        return IncidentResponse.from(service.restore(id, req.rootCauseCode()));
    }

    @PostMapping("/incidents/{id}/close")
    public IncidentResponse close(@PathVariable Long id) {
        return IncidentResponse.from(service.close(id));
    }
}
