package com.dke.airline.crew_scheduling.integration;

/**
 * Sends roster notifications to a crew member (crew app push, crew portal, SMS).
 * Production: an adapter to the airline's crew communication platform.
 */
public interface CrewNotificationGateway {

    void notify(String crewId, String message);
}
