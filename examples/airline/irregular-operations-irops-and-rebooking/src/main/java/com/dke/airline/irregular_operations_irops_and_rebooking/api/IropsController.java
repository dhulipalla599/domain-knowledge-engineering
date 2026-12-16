package com.dke.airline.irregular_operations_irops_and_rebooking.api;

import com.dke.airline.irregular_operations_irops_and_rebooking.service.IropsService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class IropsController {

    private final IropsService service;

    public IropsController(IropsService service) {
        this.service = service;
    }

    @PostMapping("/disruptions")
    public DisruptionResponse declare(@Valid @RequestBody DisruptionRequest request) {
        return DisruptionResponse.from(service.declareDisruption(
                request.flightNumber(), request.type(), request.delayMinutes(), request.reason()));
    }

    @GetMapping("/flights/{flightNumber}/rebookings")
    public List<RebookingResponse> rebookings(@PathVariable String flightNumber) {
        return service.casesFor(flightNumber).stream().map(RebookingResponse::from).toList();
    }

    @PostMapping("/rebookings/{id}/protect")
    public RebookingResponse protect(@PathVariable long id, @Valid @RequestBody ProtectRequest request) {
        return RebookingResponse.from(service.protect(id, request.flightNumber()));
    }

    @PostMapping("/rebookings/{id}/accept")
    public RebookingResponse accept(@PathVariable long id) {
        return RebookingResponse.from(service.accept(id));
    }

    @PostMapping("/rebookings/{id}/refund")
    public RebookingResponse refund(@PathVariable long id) {
        return RebookingResponse.from(service.refund(id));
    }
}
