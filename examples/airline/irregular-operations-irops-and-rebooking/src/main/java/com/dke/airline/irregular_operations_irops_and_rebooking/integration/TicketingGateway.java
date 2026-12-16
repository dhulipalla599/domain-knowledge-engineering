package com.dke.airline.irregular_operations_irops_and_rebooking.integration;

/** Port to the airline's ticketing / e-ticket server. Production: the PSS reissue or exchange API. */
public interface TicketingGateway {

    /** Reissues the ticket onto the new flight under an involuntary-change waiver; returns the new ticket number. */
    String reissue(String oldTicketNumber, String newFlightNumber);
}
