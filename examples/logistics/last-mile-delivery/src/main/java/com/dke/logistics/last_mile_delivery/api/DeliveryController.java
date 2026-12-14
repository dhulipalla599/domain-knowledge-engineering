package com.dke.logistics.last_mile_delivery.api;

import com.dke.logistics.last_mile_delivery.api.DeliveryDtos.DeliveryResponse;
import com.dke.logistics.last_mile_delivery.api.DeliveryDtos.FailedAttemptRequest;
import com.dke.logistics.last_mile_delivery.api.DeliveryDtos.ProofOfDeliveryRequest;
import com.dke.logistics.last_mile_delivery.service.DeliveryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService service;

    public DeliveryController(DeliveryService service) {
        this.service = service;
    }

    @GetMapping
    public List<DeliveryResponse> route(@RequestParam String routeId) {
        return service.route(routeId).stream().map(DeliveryResponse::from).toList();
    }

    @GetMapping("/{id}")
    public DeliveryResponse get(@PathVariable String id) {
        return DeliveryResponse.from(service.get(id));
    }

    @PostMapping("/{id}/dispatch")
    public DeliveryResponse dispatch(@PathVariable String id) {
        return DeliveryResponse.from(service.dispatch(id));
    }

    @PostMapping("/{id}/proof-of-delivery")
    public DeliveryResponse confirmDelivery(@PathVariable String id,
                                            @Valid @RequestBody ProofOfDeliveryRequest request) {
        return DeliveryResponse.from(service.confirmDelivery(id, request.toDomain()));
    }

    @PostMapping("/{id}/failed-attempts")
    public DeliveryResponse failAttempt(@PathVariable String id, @Valid @RequestBody FailedAttemptRequest request) {
        return DeliveryResponse.from(service.recordFailedAttempt(id, request.driverId(), request.reason()));
    }
}
