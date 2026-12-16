package com.dke.airline.irregular_operations_irops_and_rebooking.api;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.FlightStatus;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.RebookingStatus;
import com.dke.airline.irregular_operations_irops_and_rebooking.service.IropsService.DisruptionOutcome;
import java.util.List;

public record DisruptionResponse(String flightNumber, FlightStatus flightStatus, int delayMinutes,
                                 long protectedCount, long openCount, List<RebookingResponse> cases) {

    static DisruptionResponse from(DisruptionOutcome outcome) {
        List<RebookingResponse> cases = outcome.cases().stream().map(RebookingResponse::from).toList();
        return new DisruptionResponse(outcome.flight().getFlightNumber(), outcome.flight().getStatus(),
                outcome.flight().getDelayMinutes(),
                cases.stream().filter(c -> c.status() == RebookingStatus.PROTECTED).count(),
                cases.stream().filter(c -> c.status() == RebookingStatus.OPEN).count(),
                cases);
    }
}
