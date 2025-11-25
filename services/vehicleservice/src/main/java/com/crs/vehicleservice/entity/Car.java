package com.crs.vehicleservice.entity;


import com.crs.vehicleservice.enums.CarCategory;
import com.crs.vehicleservice.enums.CarStatus;
import com.crs.vehicleservice.enums.FuelType;
import com.crs.vehicleservice.enums.Transmission;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cars")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long carId;

    @Column(nullable = false)
    private Long outletId;

    @Column(nullable = false)
    private String brand;

    @Column(name = "model_year", nullable = false)
    private int year;

    @Column(nullable = false)
    private String model;

    @Column(name = "license_plate", nullable = false)
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type", nullable = false)
    private FuelType fuelType;

    @Column(nullable = false)
    private double mileage;

    @Column(name = "daily_rate", nullable = false)
    private BigDecimal dailyRate;

    @Column(nullable = false)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Transmission transmission;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarStatus status;

    @ElementCollection
    @Column
    private List<String> images = new ArrayList<>();

    private List<String> features;

    @Column(name = "location_name")
    private String locationName;

    @Column(nullable = false)
    private int seats;

    @Column(name = "engine", nullable = false)
    private String engine;


    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isDeleted;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getName(){
        return this.brand + " " + this.model + " (" + this.year + ")";
    }
}
