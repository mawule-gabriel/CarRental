package com.crs.carrentalservice.entity;

import com.crs.carrentalservice.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;


@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Getter
@Setter
@Table(name = "vehicle_bookings")
public class VehicleBooking {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;
    @Column(unique = true, nullable = false)
    private String publicId;
    private Long  rentalCompanyId ;
    private String vehicleName;
    private  Long customerId;
    private Long vehicleId;
    private  String customerName;
    private String customerEmail;
    private  Long outletId;
    @Enumerated(EnumType.STRING)
    private BookingStatus bookingStatus;
    private double pickupLocation;
    private double returnLocation;
    private LocalDate startDate;
    private  LocalDate endDate;
    private String transactionReference;
    private String vehicleImageUrl;
    private BigDecimal totalCost;
    private BigDecimal securityDeposit;
    private String licensePlate;


    @PrePersist
    private void generatePublicId() {
        if (this.publicId == null) {
            this.publicId = "BK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
    }




}
