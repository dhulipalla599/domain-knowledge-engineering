package com.dke.banking.loan_origination;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Entry point for the "Loan Origination" example. Run with: mvn spring-boot:run */
@SpringBootApplication
public class LoanOriginationApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoanOriginationApplication.class, args);
    }

    /** Injected everywhere "now" matters (offer expiry), so tests can control time. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
