package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain;

import java.util.Set;

/** Lifecycle of one medallion pipeline run: each layer must finish before the next starts. */
public enum RunStatus {
    STARTED, BRONZE_LOADED, SILVER_LOADED, GOLD_PUBLISHED, FAILED;

    public boolean canTransitionTo(RunStatus next) {
        return switch (this) {
            case STARTED -> Set.of(BRONZE_LOADED, FAILED).contains(next);
            case BRONZE_LOADED -> Set.of(SILVER_LOADED, FAILED).contains(next);
            case SILVER_LOADED -> Set.of(GOLD_PUBLISHED, FAILED).contains(next);
            case GOLD_PUBLISHED, FAILED -> false;
        };
    }
}
