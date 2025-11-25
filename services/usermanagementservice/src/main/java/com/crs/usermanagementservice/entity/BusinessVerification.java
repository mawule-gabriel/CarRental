package com.crs.usermanagementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.crs.usermanagementservice.enums.Status;

import java.util.Date;

@Entity
@Getter
@Setter
@Table(name = "businessverification")
public class BusinessVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long businessverificationid;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "companyid", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private Integer attempts = 1;

    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    private Date createdAt;

}


