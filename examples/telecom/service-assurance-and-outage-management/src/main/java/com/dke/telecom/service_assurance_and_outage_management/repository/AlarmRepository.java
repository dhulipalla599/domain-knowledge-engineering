package com.dke.telecom.service_assurance_and_outage_management.repository;

import com.dke.telecom.service_assurance_and_outage_management.domain.Alarm;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlarmRepository extends JpaRepository<Alarm, Long> {

    Optional<Alarm> findBySourceAlarmId(String sourceAlarmId);
}
