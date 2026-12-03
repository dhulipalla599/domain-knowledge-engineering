package com.dke.banking.loan_origination.api;

import com.dke.banking.loan_origination.service.LoanOriginationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class LoanApplicationController {

    private final LoanOriginationService service;

    public LoanApplicationController(LoanOriginationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplicationResponse submit(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                          @Valid @RequestBody SubmitApplicationRequest request) {
        return LoanApplicationResponse.from(service.submit(idempotencyKey, request.applicantId(),
                request.amount(), request.termMonths(), request.creditCheckConsent()));
    }

    @GetMapping("/{id}")
    public LoanApplicationResponse get(@PathVariable UUID id) {
        return LoanApplicationResponse.from(service.get(id));
    }

    @GetMapping
    public List<LoanApplicationResponse> forApplicant(@RequestParam String applicantId) {
        return service.forApplicant(applicantId).stream().map(LoanApplicationResponse::from).toList();
    }

    @PostMapping("/{id}/referral-decision")
    public LoanApplicationResponse resolveReferral(@PathVariable UUID id,
                                                   @Valid @RequestBody ReferralDecisionRequest request) {
        return LoanApplicationResponse.from(service.resolveReferral(id, request.approve(), request.note()));
    }

    @PostMapping("/{id}/accept")
    public LoanApplicationResponse accept(@PathVariable UUID id) {
        return LoanApplicationResponse.from(service.acceptOffer(id));
    }

    @PostMapping("/{id}/fund")
    public LoanApplicationResponse fund(@PathVariable UUID id) {
        return LoanApplicationResponse.from(service.fund(id));
    }
}
