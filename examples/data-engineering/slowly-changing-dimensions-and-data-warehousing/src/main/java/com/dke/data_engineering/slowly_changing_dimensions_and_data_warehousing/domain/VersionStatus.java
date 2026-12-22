package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain;

/** Lifecycle of one row in dim_customer. */
public enum VersionStatus {
    /** Placeholder created because a sale arrived before its customer. */
    INFERRED,
    /** The open version: describes the customer from valid_from onwards. */
    CURRENT,
    /** Closed by a newer version. History, so its tracked attributes never change again. */
    EXPIRED;

    public boolean canMoveTo(VersionStatus next) {
        return switch (this) {
            case INFERRED -> next == CURRENT;
            case CURRENT -> next == EXPIRED;
            case EXPIRED -> false;
        };
    }
}
