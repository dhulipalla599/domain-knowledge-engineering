package com.dke.airline.irregular_operations_irops_and_rebooking.repository;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.Booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByFlightNumber(String flightNumber);
}
