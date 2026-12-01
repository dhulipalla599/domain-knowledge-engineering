package com.dke.telecom.network_provisioning;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Entry point for the "Network Provisioning" example. Run with: mvn spring-boot:run */
@SpringBootApplication
public class NetworkProvisioningApplication {

    public static void main(String[] args) {
        SpringApplication.run(NetworkProvisioningApplication.class, args);
    }

    /** One clock for the whole app, so timestamps are testable. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
