package com.dke.logistics.last_mile_delivery.integration;

/** Port to the SMS / e-mail / push provider that tells recipients where their parcel is. */
public interface CustomerNotifier {

    void notify(String trackingNumber, String message);
}
