package com.crs.usermanagementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    private Long userid;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private boolean emailVerified = false;

    @Column(length = 50)
    private String role;

    private String fullName;

    private String phoneNumber;

    private String profilePictureUrl;

    private String addressLabel;

    private String country;

    private String address;

    private String stateProvince;

    private String city;

    private String zipCode;
}
