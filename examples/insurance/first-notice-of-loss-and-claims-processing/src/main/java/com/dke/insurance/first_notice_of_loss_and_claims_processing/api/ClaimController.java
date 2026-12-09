package com.dke.insurance.first_notice_of_loss_and_claims_processing.api;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.ClaimStatus;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.service.ClaimService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /** FNOL intake. 201 for a new claim, 200 when the same Idempotency-Key is replayed. */
    @PostMapping
    public ResponseEntity<ClaimResponse> reportLoss(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                                    @Valid @RequestBody FnolRequest req) {
        var result = claimService.reportLoss(idempotencyKey, req.policyNumber(), req.lossDate(),
                req.peril().toUpperCase(), req.description(), req.estimatedLoss());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ClaimResponse.from(result.claim()));
    }

    @PostMapping("/{id}/settlement")
    public ClaimResponse settle(@PathVariable Long id, @Valid @RequestBody SettlementRequest req) {
        return ClaimResponse.from(claimService.settle(id, req.adjusterId(), req.assessedLoss()));
    }

    @GetMapping("/{id}")
    public ClaimResponse get(@PathVariable Long id) {
        return ClaimResponse.from(claimService.get(id));
    }

    @GetMapping
    public List<ClaimResponse> byStatus(@RequestParam ClaimStatus status) {
        return claimService.byStatus(status).stream().map(ClaimResponse::from).toList();
    }
}
