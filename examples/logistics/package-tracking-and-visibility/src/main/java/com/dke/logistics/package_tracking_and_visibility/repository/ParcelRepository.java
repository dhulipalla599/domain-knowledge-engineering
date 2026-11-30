package com.dke.logistics.package_tracking_and_visibility.repository;

import com.dke.logistics.package_tracking_and_visibility.domain.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParcelRepository extends JpaRepository<Parcel, String> {
}
