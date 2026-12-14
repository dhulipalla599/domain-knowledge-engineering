package com.dke.logistics.last_mile_delivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

/** Entry point for the "Last-Mile Delivery" example. Run with: mvn spring-boot:run */
@SpringBootApplication
public class LastMileDeliveryApplication {

    public static void main(String[] args) {
        SpringApplication.run(LastMileDeliveryApplication.class, args);
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
