package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

/**
 * One version of a customer. The surrogate key identifies the version, customerId identifies the customer.
 * The version is valid from validFrom (inclusive) to validTo (exclusive).
 */
@Entity
@Table(name = "dim_customer", uniqueConstraints = @UniqueConstraint(columnNames = {"customer_id", "valid_from"}))
public class CustomerVersion {

    /** The first version starts here, so a sale of any date finds a version. */
    public static final LocalDate BEGINNING = LocalDate.of(1900, 1, 1);
    public static final LocalDate END_OF_TIME = LocalDate.of(9999, 12, 31);
    public static final String UNKNOWN = "Unknown";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerKey;

    @Column(nullable = false)
    private String customerId;
    @Column(nullable = false)
    private String name;      // Type 1
    @Column(nullable = false)
    private String email;     // Type 1
    @Column(nullable = false)
    private String region;    // Type 2
    @Column(nullable = false)
    private String segment;   // Type 2
    @Column(nullable = false)
    private LocalDate validFrom;
    @Column(nullable = false)
    private LocalDate validTo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VersionStatus status;

    protected CustomerVersion() {
    }

    private CustomerVersion(String customerId, String name, String email, String region, String segment,
                            LocalDate validFrom, VersionStatus status) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.region = region;
        this.segment = segment;
        this.validFrom = validFrom;
        this.validTo = END_OF_TIME;
        this.status = status;
    }

    public static CustomerVersion first(String customerId, String name, String email, String region, String segment) {
        return new CustomerVersion(customerId, name, email, region, segment, BEGINNING, VersionStatus.CURRENT);
    }

    public static CustomerVersion inferred(String customerId) {
        return new CustomerVersion(customerId, UNKNOWN, UNKNOWN, UNKNOWN, UNKNOWN, BEGINNING, VersionStatus.INFERRED);
    }

    /** Closes this version on the given date and returns the version that replaces it from that date. */
    public CustomerVersion supersede(String newRegion, String newSegment, LocalDate effectiveDate) {
        if (!effectiveDate.isAfter(validFrom)) {
            throw new IllegalStateException("New version must start after " + validFrom);
        }
        moveTo(VersionStatus.EXPIRED);
        this.validTo = effectiveDate;
        return new CustomerVersion(customerId, name, email, newRegion, newSegment, effectiveDate, VersionStatus.CURRENT);
    }

    /** Fills in a placeholder. The surrogate key stays the same, so sales already loaded stay linked. */
    public void complete(String name, String email, String region, String segment) {
        moveTo(VersionStatus.CURRENT);
        this.name = name;
        this.email = email;
        this.region = region;
        this.segment = segment;
    }

    /** Type 1: overwrite without keeping history. */
    public void correct(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public boolean hasSameContact(String name, String email) {
        return this.name.equals(name) && this.email.equals(email);
    }

    public boolean hasSameTrackedAttributes(String region, String segment) {
        return this.region.equals(region) && this.segment.equals(segment);
    }

    public boolean isInferred() {
        return status == VersionStatus.INFERRED;
    }

    private void moveTo(VersionStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Customer version cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public Long getCustomerKey() { return customerKey; }
    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRegion() { return region; }
    public String getSegment() { return segment; }
    public LocalDate getValidFrom() { return validFrom; }
    public LocalDate getValidTo() { return validTo; }
    public VersionStatus getStatus() { return status; }
}
