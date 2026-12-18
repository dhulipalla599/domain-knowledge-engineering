package com.dke.healthcare.prior_authorization.api;

import com.dke.healthcare.prior_authorization.domain.AuthStatus;
import com.dke.healthcare.prior_authorization.service.PriorAuthService;
import com.dke.healthcare.prior_authorization.service.PriorAuthService.SubmitCommand;
import com.dke.healthcare.prior_authorization.service.PriorAuthService.SubmitResult;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prior-auths")
public class PriorAuthController {

    private final PriorAuthService service;

    public PriorAuthController(PriorAuthService service) {
        this.service = service;
    }

    /** 201 for a new request, 200 when the Idempotency-Key was already used (safe provider retry). */
    @PostMapping
    public ResponseEntity<PriorAuthResponse> submit(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                                    @Valid @RequestBody SubmitPriorAuthRequest body) {
        SubmitResult result = service.submit(new SubmitCommand(idempotencyKey, body.memberId(),
                body.providerNpi(), body.serviceCode(), body.diagnosisCode(), body.units(),
                body.serviceDate(), body.urgency()));
        PriorAuthResponse response = PriorAuthResponse.from(result.request());
        return result.created()
                ? ResponseEntity.created(URI.create("/api/prior-auths/" + response.id())).body(response)
                : ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public PriorAuthResponse get(@PathVariable UUID id) {
        return PriorAuthResponse.from(service.get(id));
    }

    @GetMapping
    public List<PriorAuthResponse> queue(@RequestParam(defaultValue = "PENDED") AuthStatus status) {
        return service.queue(status).stream().map(PriorAuthResponse::from).toList();
    }

    @PostMapping("/{id}/decision")
    public PriorAuthResponse decide(@PathVariable UUID id, @Valid @RequestBody DecisionRequest body) {
        return PriorAuthResponse.from(service.decide(id, body.outcome(), body.reviewerId(), body.reason()));
    }
}
