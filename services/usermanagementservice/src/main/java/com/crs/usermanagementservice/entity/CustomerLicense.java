package com.crs.usermanagementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.crs.usermanagementservice.enums.Status;

@Getter
@Setter
@Entity
@Table(name = "customerlicense")
public class CustomerLicense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerlicenseid;

    @Column(nullable = false, unique = true)
    private Long userid;

    @Column(nullable = false)
    private String licenseNumber;

    @Column(nullable = false)
    private String countryOfIssue;


    private String licenseFileUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public CustomerLicense() {
        this.status = Status.PENDING;
    }
}
