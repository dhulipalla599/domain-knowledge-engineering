package com.dke.airline.irregular_operations_irops_and_rebooking.integration;

import java.util.List;

/** Port to passenger messaging. Production: SMS, email and app push via a messaging provider. */
public interface NotificationGateway {

    void send(String recordLocator, String message);

    List<String> sent();
}
