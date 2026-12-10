package com.dke.capital_markets.portfolio_accounting_and_positions;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Entry point for the "Portfolio Accounting and Positions" example. Run with: mvn spring-boot:run */
@SpringBootApplication
public class PortfolioAccountingAndPositionsApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortfolioAccountingAndPositionsApplication.class, args);
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
