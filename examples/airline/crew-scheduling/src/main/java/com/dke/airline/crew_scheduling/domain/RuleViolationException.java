package com.dke.airline.crew_scheduling.domain;

import java.util.List;

/** A business rule was broken. LEGALITY maps to HTTP 422, STATE to HTTP 409. */
public class RuleViolationException extends RuntimeException {

    public enum Kind { LEGALITY, STATE }

    private final Kind kind;
    private final List<String> violations;

    public RuleViolationException(Kind kind, List<String> violations) {
        super(String.join("; ", violations));
        this.kind = kind;
        this.violations = List.copyOf(violations);
    }

    public Kind kind() { return kind; }
    public List<String> violations() { return violations; }
}
