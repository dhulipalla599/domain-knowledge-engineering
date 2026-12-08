package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.integration;

import java.util.List;

/** Where raw source files land. In production: an S3 landing bucket. */
public interface LandingZone {

    /** Returns the data lines of a file (header and blank lines removed). */
    List<String> readLines(String sourceFile);
}
