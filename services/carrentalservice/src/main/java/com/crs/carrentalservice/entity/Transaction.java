package com.crs.carrentalservice.entity;

import com.crs.carrentalservice.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter

@NoArgsConstructor
@Table(name = "transactions")
@Entity

public class Transaction {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;
    @Column(nullable = false, unique = true)
    private String publicId;
    private String customerEmail;
    @OneToOne(fetch = FetchType.LAZY)
    private VehicleBooking booking;
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    private LocalDateTime transactionDate;
    private String method;
    private BigDecimal paymentAmount;


    @PrePersist
    public void generateTransactionCode() {
        if (this.publicId == null) {
            this.publicId = "TN-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        }
    }

}
