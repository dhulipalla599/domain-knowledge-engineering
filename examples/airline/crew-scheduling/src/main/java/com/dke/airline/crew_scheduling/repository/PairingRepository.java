package com.dke.airline.crew_scheduling.repository;

import com.dke.airline.crew_scheduling.domain.Pairing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PairingRepository extends JpaRepository<Pairing, String> {
}
