package com.dke.telecom.service_assurance_and_outage_management.service;

public class IncidentNotFound extends RuntimeException {
    public IncidentNotFound(Long id) {
        super("Incident " + id + " not found");
    }
}
