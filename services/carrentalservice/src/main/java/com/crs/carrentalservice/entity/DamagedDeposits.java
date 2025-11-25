package com.crs.carrentalservice.entity;
import com.crs.carrentalservice.enums.VehicleCondition;
import jakarta.persistence.*;
import org.apache.tomcat.Jar;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
public class DamagedDeposits {


    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private  Long Id;

    @OneToOne
    @JoinColumn(name = "bookingId")

    private VehicleBooking booking;


    @OneToOne
    @JoinColumn(name = "customerId")
    private  Customers customer;
    private BigInteger depositedAmount;

    private LocalDateTime returnDate;

    private BigInteger refundAmount;

    private  BigInteger damagedAmount;

    private  String damagedDescription;

    @ElementCollection
    @CollectionTable(name = "damaged_photos", joinColumns=  @JoinColumn (name = "damaged_deposit_id") )
    @Column(name="photo_url")
    private Set<String> uploadedPhotosUrls;

    private  BigInteger damagedCost;

    @Enumerated(EnumType.STRING)
    private VehicleCondition vehicleCondition;
}
