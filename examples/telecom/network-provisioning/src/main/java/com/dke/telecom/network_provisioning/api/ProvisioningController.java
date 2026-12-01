package com.dke.telecom.network_provisioning.api;

import com.dke.telecom.network_provisioning.service.ProvisioningService;
import com.dke.telecom.network_provisioning.service.ProvisioningService.Submission;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/provisioning-orders")
public class ProvisioningController {

    private final ProvisioningService service;

    public ProvisioningController(ProvisioningService service) {
        this.service = service;
    }

    /** 201 for a new order, 200 when the same externalOrderId is replayed. */
    @PostMapping
    public ResponseEntity<ProvisioningOrderView> submit(@Valid @RequestBody ProvisioningOrderRequest req) {
        Submission s = service.submit(req.externalOrderId(), req.accountId(), req.exchangeCode(), req.bandwidthMbps());
        return ResponseEntity.status(s.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(ProvisioningOrderView.of(s.order()));
    }

    @GetMapping("/{orderId}")
    public ProvisioningOrderView get(@PathVariable String orderId) {
        return ProvisioningOrderView.of(service.get(orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public ProvisioningOrderView cancel(@PathVariable String orderId) {
        return ProvisioningOrderView.of(service.cancel(orderId));
    }
}
