package com.dke.airline.irregular_operations_irops_and_rebooking.repository;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.Flight;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightNumber(String flightNumber);

    List<Flight> findByOriginAndDestinationOrderByScheduledDepartureAsc(String origin, String destination);
}
