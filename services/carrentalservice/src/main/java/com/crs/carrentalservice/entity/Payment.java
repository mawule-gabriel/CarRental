package com.crs.carrentalservice.entity;

import com.crs.carrentalservice.enums.PaymentStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
public class Payment {
    @Id
    private Long Id;



    private BigDecimal amount;


    private String currency;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;


    private String PaymentMethod;

    private String transactionReference;

    private LocalDateTime createdUpdatedAt;

    private LocalDateTime  PaymentDate;
    private  String  description;
    private LocalDateTime updatedAt;


}
