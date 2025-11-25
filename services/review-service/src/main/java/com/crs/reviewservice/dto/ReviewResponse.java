package com.crs.reviewservice.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ReviewResponse(
        String feedback,
        String reply,
        LocalDateTime createdAt,
        String profilePictureUrl,
        String customerName,
        Double rating,
        String carName,
        int likes
) {
}