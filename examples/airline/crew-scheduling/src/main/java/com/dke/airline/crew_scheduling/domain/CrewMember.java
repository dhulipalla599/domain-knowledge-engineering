package com.dke.airline.crew_scheduling.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A pilot or cabin crew member. The id is the airline's employee number. */
@Entity
@Table(name = "crew_member")
public class CrewMember {

    @Id
    private String id;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CrewRank crewRank;

    /** Home base airport (IATA code) where duties start and end. */
    @Column(nullable = false, length = 3)
    private String base;

    /** Aircraft type the crew member is currently qualified on, e.g. A320. */
    @Column(nullable = false)
    private String qualifiedType;

    protected CrewMember() {
    }

    public CrewMember(String id, String fullName, CrewRank crewRank, String base, String qualifiedType) {
        this.id = id;
        this.fullName = fullName;
        this.crewRank = crewRank;
        this.base = base;
        this.qualifiedType = qualifiedType;
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public CrewRank getCrewRank() { return crewRank; }
    public String getBase() { return base; }
    public String getQualifiedType() { return qualifiedType; }
}
