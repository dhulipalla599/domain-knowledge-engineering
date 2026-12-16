package com.dke.airline.irregular_operations_irops_and_rebooking.domain;

import java.util.List;

/** A business rule (422) or a lifecycle/state rule (409) was broken. */
public class RuleViolationException extends RuntimeException {

    public enum Kind { RULE, STATE }

    private final Kind kind;
    private final List<String> violations;

    public RuleViolationException(Kind kind, List<String> violations) {
        super(String.join("; ", violations));
        this.kind = kind;
        this.violations = List.copyOf(violations);
    }

    public static RuleViolationException state(String message) {
        return new RuleViolationException(Kind.STATE, List.of(message));
    }

    public Kind kind() {
        return kind;
    }

    public List<String> violations() {
        return violations;
    }
}
