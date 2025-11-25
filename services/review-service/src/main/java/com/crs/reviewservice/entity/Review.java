package com.crs.reviewservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "reviews")
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long reservationId;

    @Column(nullable = false)
    private Long carId;

    @Column(nullable = false)
    private Long outletId;

    @Column(nullable = false)
    private Long companyId;

    @Column(nullable = false)
    private Long customerId;

    @Column(length = 200)
    private String feedback;

    @Column(length = 200)
    private String reply;

    @Column(nullable = false)
    private int rating = 0;

    @Column(nullable = false)
    private int likes = 0;

    private String customerName;

    private String profilePictureUrl;

    private String carName;

    @ElementCollection
    @CollectionTable(name = "review_likes", joinColumns = @JoinColumn(name = "review_id"))
    @Column(name = "user_id")
    private List<Long> likedBy = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;
}