package com.crs.usermanagementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "company")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long companyid;

    @Column(nullable = false)
    private String name;

    private String locationName;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    private String contactInfo;

    private String businessRegDocumentUrl;

    private String logoUrl;

    @Column(nullable = false)
    private Boolean verified;

    @Column(nullable = false)
    private Long adminid;

    @Column(name = "admin_email")
    private String adminEmail;

    private boolean emailVerified = false;

    private String adminFullName;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL)
    private List<Outlet> outlets;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> rentalRequirements;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> insuranceCoverage;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> fuelPolicy;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> additionalFees;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> cancellationPolicy;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> operatingHours;

    private BigDecimal taxRate;

    private BigDecimal startPrice;
}
