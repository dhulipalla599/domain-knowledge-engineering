package com.dke.telecom.service_assurance_and_outage_management.repository;

import com.dke.telecom.service_assurance_and_outage_management.domain.Incident;
import com.dke.telecom.service_assurance_and_outage_management.domain.IncidentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    /** Latest not-yet-closed incident at a site: the correlation candidate. */
    Optional<Incident> findFirstBySiteIdAndStatusNotOrderByDetectedAtDesc(String siteId, IncidentStatus status);

    List<Incident> findByStatusOrderByPriorityAscDetectedAtAsc(IncidentStatus status);
}
