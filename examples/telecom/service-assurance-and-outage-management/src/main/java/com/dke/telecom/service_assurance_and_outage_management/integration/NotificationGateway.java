package com.dke.telecom.service_assurance_and_outage_management.integration;

/** Port to paging (on-call engineers) and customer messaging (SMS, app, status page). */
public interface NotificationGateway {

    void pageOnCall(Long incidentId, String message);

    void notifyCustomers(String siteId, int subscribers, String message);
}
