package com.dke.logistics.package_tracking_and_visibility;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Entry point for the "Package Tracking and Visibility" example. Run with: mvn spring-boot:run */
@SpringBootApplication
public class PackageTrackingAndVisibilityApplication {

    public static void main(String[] args) {
        SpringApplication.run(PackageTrackingAndVisibilityApplication.class, args);
    }

    /** One clock for the whole app, so the "scan dated in the future" rule is testable. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
