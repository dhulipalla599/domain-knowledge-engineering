package com.dke.airline.irregular_operations_irops_and_rebooking.api;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.LoyaltyTier;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.RebookingCase;
import com.dke.airline.irregular_operations_irops_and_rebooking.domain.RebookingStatus;

public record RebookingResponse(long id, String recordLocator, String passengerName, LoyaltyTier tier,
                                String originalFlight, String protectedFlight, String ticketNumber,
                                RebookingStatus status) {

    static RebookingResponse from(RebookingCase c) {
        return new RebookingResponse(c.getId(), c.getRecordLocator(), c.getPassengerName(), c.getTier(),
                c.getOriginalFlightNumber(), c.getProtectedFlightNumber(), c.getTicketNumber(), c.getStatus());
    }
}
