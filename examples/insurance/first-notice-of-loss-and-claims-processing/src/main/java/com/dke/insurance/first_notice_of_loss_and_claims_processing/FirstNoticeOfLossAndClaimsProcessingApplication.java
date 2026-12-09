package com.dke.insurance.first_notice_of_loss_and_claims_processing;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Entry point for the "First Notice of Loss and Claims Processing" example. Run with: mvn spring-boot:run */
@SpringBootApplication
public class FirstNoticeOfLossAndClaimsProcessingApplication {

    public static void main(String[] args) {
        SpringApplication.run(FirstNoticeOfLossAndClaimsProcessingApplication.class, args);
    }

    /** Injected so date rules (late notice, policy period) can be tested with a fixed clock. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
