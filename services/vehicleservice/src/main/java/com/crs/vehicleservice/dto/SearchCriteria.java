package com.crs.vehicleservice.dto;

import lombok.Builder;

import java.util.List;

/**
 * DTO for Search Criteria.
 * This record is used to encapsulate all possible search criteria for vehicle searches.
 */
@Builder
public record SearchCriteria(
        List<String> fuelType,
        List<Double> dailyRate,
        List<String> category,
        List<String> features,
        List<String> transmission,
        List<String> model,
        List<Integer> year,
        List<String> engine,
        List<String> brand,
        List<String> status,
        List<String> locationName
) {
}
