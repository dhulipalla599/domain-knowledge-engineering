package com.dke.logistics.package_tracking_and_visibility.integration;

/** Port for SMS/email/push. Production adapter: Amazon SNS / SES or a CPaaS provider. */
public interface CustomerNotifier {

    void notify(String trackingNumber, String message);
}
