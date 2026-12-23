package com.dke.insurance.claims_fraud_detection.api;

import com.dke.insurance.claims_fraud_detection.api.ApiModels.AssignRequest;
import com.dke.insurance.claims_fraud_detection.api.ApiModels.Outcome;
import com.dke.insurance.claims_fraud_detection.api.ApiModels.OutcomeRequest;
import com.dke.insurance.claims_fraud_detection.api.ApiModels.ScreenClaimRequest;
import com.dke.insurance.claims_fraud_detection.api.ApiModels.ScreeningResponse;
import com.dke.insurance.claims_fraud_detection.domain.ScreeningStatus;
import com.dke.insurance.claims_fraud_detection.service.FraudScreeningService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fraud-screenings")
public class FraudScreeningController {

    private final FraudScreeningService service;

    public FraudScreeningController(FraudScreeningService service) {
        this.service = service;
    }

    /** 201 for a claim's first screening, 200 for a replay or a newer version of the same claim. */
    @PostMapping
    public ResponseEntity<ScreeningResponse> screen(@Valid @RequestBody ScreenClaimRequest request) {
        var result = service.screen(request.toFacts());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ScreeningResponse.from(result.screening()));
    }

    @GetMapping("/{id}")
    public ScreeningResponse get(@PathVariable Long id) {
        return ScreeningResponse.from(service.get(id));
    }

    @GetMapping
    public List<ScreeningResponse> byStatus(@RequestParam ScreeningStatus status) {
        return service.byStatus(status).stream().map(ScreeningResponse::from).toList();
    }

    @PostMapping("/{id}/investigation")
    public ScreeningResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        return ScreeningResponse.from(service.assign(id, request.investigatorId()));
    }

    @PostMapping("/{id}/outcome")
    public ScreeningResponse close(@PathVariable Long id, @Valid @RequestBody OutcomeRequest request) {
        return ScreeningResponse.from(service.close(id, request.outcome() == Outcome.FRAUD_CONFIRMED,
                request.investigatorId(), request.approverId(), request.evidence()));
    }
}
