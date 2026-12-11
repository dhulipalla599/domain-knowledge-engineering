package com.dke.retail.loyalty_program.integration;

/** Port to the CRM / messaging platform that sends members email, SMS or app push notifications. */
public interface MemberNotifier {

    void notify(String memberId, String message);
}
