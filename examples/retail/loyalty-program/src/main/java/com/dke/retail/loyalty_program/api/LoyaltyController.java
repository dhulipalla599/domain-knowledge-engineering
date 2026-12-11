package com.dke.retail.loyalty_program.api;

import com.dke.retail.loyalty_program.api.LoyaltyDtos.EarnRequest;
import com.dke.retail.loyalty_program.api.LoyaltyDtos.EarnResponse;
import com.dke.retail.loyalty_program.api.LoyaltyDtos.LedgerEntryResponse;
import com.dke.retail.loyalty_program.api.LoyaltyDtos.MemberResponse;
import com.dke.retail.loyalty_program.api.LoyaltyDtos.RedeemRequest;
import com.dke.retail.loyalty_program.api.LoyaltyDtos.RedemptionResponse;
import com.dke.retail.loyalty_program.api.LoyaltyDtos.ReserveResponse;
import com.dke.retail.loyalty_program.service.LoyaltyService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LoyaltyController {

    private final LoyaltyService service;

    public LoyaltyController(LoyaltyService service) {
        this.service = service;
    }

    @GetMapping("/members/{memberId}")
    public MemberResponse member(@PathVariable String memberId) {
        return MemberResponse.from(service.member(memberId));
    }

    @GetMapping("/members/{memberId}/ledger")
    public List<LedgerEntryResponse> ledger(@PathVariable String memberId) {
        return service.ledger(memberId).stream().map(LedgerEntryResponse::from).toList();
    }

    @PostMapping("/members/{memberId}/earn")
    public ResponseEntity<EarnResponse> earn(@PathVariable String memberId, @Valid @RequestBody EarnRequest request) {
        var result = service.earn(memberId, request.orderId(), request.eligibleAmount());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(EarnResponse.from(result));
    }

    @PostMapping("/members/{memberId}/redemptions")
    public ResponseEntity<ReserveResponse> redeem(@PathVariable String memberId,
                                                  @Valid @RequestBody RedeemRequest request) {
        var result = service.reserve(memberId, request.orderId(), request.points());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ReserveResponse.from(result));
    }

    @PostMapping("/redemptions/{redemptionId}/confirm")
    public RedemptionResponse confirm(@PathVariable String redemptionId) {
        return RedemptionResponse.from(service.confirm(redemptionId));
    }

    @PostMapping("/redemptions/{redemptionId}/release")
    public RedemptionResponse release(@PathVariable String redemptionId) {
        return RedemptionResponse.from(service.release(redemptionId));
    }
}
