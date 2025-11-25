package com.crs.usermanagementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entity representing an outlet location associated with a company.
 * <p>
 * Includes details such as name, location, coordinates, contact information,
 * and status. Each outlet is linked to a single {@link Company}.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "outlet")
public class Outlet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long outletid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String name;

    private String locationName;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false, unique = true)
    private String branchCode;

    @Column(nullable = false)
    private String contactPhone;

    @Column(nullable = false)
    private String outletEmail;

    private String managerName;

    @Column(nullable = false)
    private String status = "active";
}
