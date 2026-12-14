package com.dke.logistics.last_mile_delivery.repository;

import com.dke.logistics.last_mile_delivery.domain.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, String> {

    List<Delivery> findByRouteIdOrderById(String routeId);
}
