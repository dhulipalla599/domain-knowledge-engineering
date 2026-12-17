package com.dke.banking.fraud_detection.api;

import com.dke.banking.fraud_detection.domain.AlertStatus;
import com.dke.banking.fraud_detection.domain.CustomerProfile;
import com.dke.banking.fraud_detection.service.FraudDetectionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FraudController {

    private final FraudDetectionService service;

    public FraudController(FraudDetectionService service) {
        this.service = service;
    }

    /** Real-time decision. A BLOCK or REVIEW is a normal answer (HTTP 200), not an error. */
    @PostMapping("/screenings")
    public ScreeningResponse screen(@Valid @RequestBody ScreeningRequest request) {
        return ScreeningResponse.from(service.screen(request.toDetails()));
    }

    @GetMapping("/screenings/{transactionId}")
    public ScreeningResponse screening(@PathVariable String transactionId) {
        return ScreeningResponse.from(service.findScreening(transactionId));
    }

    @GetMapping("/alerts")
    public List<AlertResponse> alerts(@RequestParam(defaultValue = "OPEN") AlertStatus status) {
        return service.alerts(status).stream().map(AlertResponse::from).toList();
    }

    @PostMapping("/alerts/{id}/assign")
    public AlertResponse assign(@PathVariable UUID id, @Valid @RequestBody AlertRequests.Assign request) {
        return AlertResponse.from(service.assign(id, request.analyst()));
    }

    @PostMapping("/alerts/{id}/resolve")
    public AlertResponse resolve(@PathVariable UUID id, @Valid @RequestBody AlertRequests.Resolve request) {
        return AlertResponse.from(service.resolve(id, request.outcome(), request.analyst(), request.note()));
    }

    @GetMapping("/customers/{customerId}")
    public CustomerResponse customer(@PathVariable String customerId) {
        CustomerProfile p = service.findProfile(customerId);
        return new CustomerResponse(p.getCustomerId(), p.getFullName(), p.getHomeCountry(),
                p.getAverageAmount(), p.isCardBlocked());
    }

    public record CustomerResponse(String customerId, String fullName, String homeCountry,
                                   java.math.BigDecimal averageAmount, boolean cardBlocked) {
    }
}
