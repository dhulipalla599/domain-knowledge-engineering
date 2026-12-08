package com.dke.data_engineering.data_lakehouse_and_medallion_architecture;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Entry point for the "Data Lakehouse and Medallion Architecture" example. Run with: mvn spring-boot:run */
@SpringBootApplication
public class DataLakehouseAndMedallionArchitectureApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataLakehouseAndMedallionArchitectureApplication.class, args);
    }

    /** Injected so tests and business-date logic never depend on the machine clock directly. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
