package com.dke.logistics.package_tracking_and_visibility.repository;

import com.dke.logistics.package_tracking_and_visibility.domain.TrackingEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackingEventRepository extends JpaRepository<TrackingEvent, Long> {

    boolean existsByEventId(String eventId);

    List<TrackingEvent> findByTrackingNumberOrderByOccurredAtAsc(String trackingNumber);
}
