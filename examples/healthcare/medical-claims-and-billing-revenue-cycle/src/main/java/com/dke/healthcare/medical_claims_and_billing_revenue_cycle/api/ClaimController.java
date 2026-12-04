package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api.ClaimDtos.ClaimResponse;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api.ClaimDtos.CreateClaimRequest;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api.ClaimDtos.RemittanceRequest;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimStatus;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.service.ClaimService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> create(@Valid @RequestBody CreateClaimRequest request) {
        ClaimResponse body = ClaimResponse.from(service.create(request));
        return ResponseEntity.created(URI.create("/api/claims/" + body.id())).body(body);
    }

    @GetMapping("/{id}")
    public ClaimResponse get(@PathVariable String id) {
        return ClaimResponse.from(service.get(id));
    }

    @GetMapping
    public List<ClaimResponse> byStatus(@RequestParam ClaimStatus status) {
        return service.byStatus(status).stream().map(ClaimResponse::from).toList();
    }

    @PostMapping("/{id}/submit")
    public ClaimResponse submit(@PathVariable String id) {
        return ClaimResponse.from(service.submit(id));
    }

    @PostMapping("/{id}/remittances")
    public ClaimResponse postRemittance(@PathVariable String id, @Valid @RequestBody RemittanceRequest request) {
        return ClaimResponse.from(service.postRemittance(id, request));
    }
}
