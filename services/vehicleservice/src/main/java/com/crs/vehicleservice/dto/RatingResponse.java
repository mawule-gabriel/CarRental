package com.crs.vehicleservice.dto;

/**
 * DTO for Rating response.
 * This record is used to transfer average rating and review count in API responses.
 */
public record RatingResponse(
        Double averageRating,
        Integer reviewCount
) {
}