package com.crs.carrentalservice.entity;

import com.crs.carrentalservice.enums.VehicleCondition;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity

public class DamagedDeposit {
    private String publicId;
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;
    @OneToOne
    @JoinColumn(name = "bookingId")

    private VehicleBooking booking;
    private Long customerId;
    private String customer;
    private BigDecimal depositedAmount;
    private LocalDate returnDate;
    private BigDecimal refundAmount;
    private BigDecimal damagedAmount;
    private String damagedDescription;
    @ElementCollection
    @CollectionTable(name = "damaged_photos", joinColumns = @JoinColumn(name = "damaged_deposit_id"))
    @Column(name = "photo_url")
    private Set<String> uploadedPhotosUrls;
    private BigInteger damagedCost;
    @Enumerated(EnumType.STRING)
    private VehicleCondition vehicleCondition;


    @PrePersist
    public void generateTransactionCode() {
        if (this.publicId == null) {
            this.publicId = "DA-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        }
    }


}
