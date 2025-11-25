package com.crs.carrentalservice.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Pricing {
    @Id
    private  Long Id;
    private LocalDate startPeriod;

    private  LocalDate endPeriod;
    private  Long  rentalDuration ;
    private  float taxRate;


}
