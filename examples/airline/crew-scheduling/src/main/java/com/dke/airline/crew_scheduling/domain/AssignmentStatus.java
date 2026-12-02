package com.dke.airline.crew_scheduling.domain;

import java.util.Set;

/** Lifecycle of a crew assignment, with the transitions the business allows. */
public enum AssignmentStatus {
    PROPOSED,
    PUBLISHED,
    ACKNOWLEDGED,
    REMOVED;

    public boolean canMoveTo(AssignmentStatus next) {
        return switch (this) {
            case PROPOSED -> Set.of(PUBLISHED, REMOVED).contains(next);
            case PUBLISHED -> Set.of(ACKNOWLEDGED, REMOVED).contains(next);
            case ACKNOWLEDGED -> next == REMOVED;
            case REMOVED -> false;
        };
    }
}
