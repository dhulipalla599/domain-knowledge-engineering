package com.dke.airline.crew_scheduling.repository;

import com.dke.airline.crew_scheduling.domain.AssignmentStatus;
import com.dke.airline.crew_scheduling.domain.CrewAssignment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CrewAssignmentRepository extends JpaRepository<CrewAssignment, UUID> {

    @EntityGraph(attributePaths = {"crewMember", "pairing"})
    Optional<CrewAssignment> findWithDetailsById(UUID id);

    @Query("""
            select a from CrewAssignment a join fetch a.pairing join fetch a.crewMember
            where a.crewMember.id = :crewId and a.status <> :excluded
            order by a.pairing.reportTime""")
    List<CrewAssignment> findRoster(@Param("crewId") String crewId,
                                    @Param("excluded") AssignmentStatus excluded);
}
