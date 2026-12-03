package com.dke.airline.crew_scheduling.repository;

import com.dke.airline.crew_scheduling.domain.CrewMember;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CrewMemberRepository extends JpaRepository<CrewMember, String> {

    /** Row lock so two schedulers cannot both pass the legality check for the same crew member. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CrewMember c where c.id = :id")
    Optional<CrewMember> findByIdForUpdate(@Param("id") String id);
}
