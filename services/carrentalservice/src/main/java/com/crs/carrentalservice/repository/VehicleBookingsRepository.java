package com.crs.carrentalservice.repository;

import com.crs.carrentalservice.entity.VehicleBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehicleBookingsRepository extends JpaRepository<VehicleBooking, Long> {

    Optional<VehicleBooking> findByTransactionReference(String reference);
}
