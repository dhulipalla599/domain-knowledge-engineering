package com.dke.logistics.package_tracking_and_visibility.api;

import com.dke.logistics.package_tracking_and_visibility.service.ScanResult;
import com.dke.logistics.package_tracking_and_visibility.service.TrackingService;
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
@RequestMapping("/api")
public class TrackingController {

    private final TrackingService tracking;

    public TrackingController(TrackingService tracking) {
        this.tracking = tracking;
    }

    @PostMapping("/scans")
    public ResponseEntity<ScanResult> recordScan(@Valid @RequestBody ScanRequest req) {
        ScanResult result = tracking.recordScan(
                req.eventId(), req.trackingNumber(), req.scanType(), req.location(), req.occurredAt());
        HttpStatus status = result.outcome() == ScanResult.Outcome.DUPLICATE ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(result);
    }

    @GetMapping("/parcels/{trackingNumber}")
    public ParcelView track(@PathVariable String trackingNumber) {
        return ParcelView.of(tracking.getParcel(trackingNumber), tracking.timeline(trackingNumber));
    }
}
