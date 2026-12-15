package com.dke.telecom.service_assurance_and_outage_management.domain;

public class IllegalIncidentStateException extends RuntimeException {
    public IllegalIncidentStateException(Long id, IncidentStatus from, IncidentStatus to) {
        super("Incident " + id + " cannot move from " + from + " to " + to);
    }
}
