package com.crs.vehicleservice.util;


import com.crs.vehicleservice.entity.Car;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static com.crs.vehicleservice.util.CustomMessages.UTILITY_CLASS_INSTANTIATE_ERROR;

public class Specifications {

    private Specifications() {
        throw new AssertionError(UTILITY_CLASS_INSTANTIATE_ERROR);
    }

    public static Specification<Car> hasCategory(List<String> category) {
        return specify(category, "category");
    }

    public static Specification<Car> hasFeatures(List<String> features) {
        return specify(features, "features");
    }

    public static Specification<Car> hasLocation(List<String> locations) {
        return specify(locations, "locationName");
    }

    public static Specification<Car> hasStatus(List<String> statuses) {
        return specify(statuses, "status");
    }

    public static Specification<Car> hasFuelType(List<String> fuelTypes) {
        return specify(fuelTypes, "fuelType");
    }

    public static Specification<Car> hasModel(List<String> models) {
        return specify(models, "model");
    }

    public static Specification<Car> hasEngine(List<String> engines) {
        return specify(engines, "engine");
    }

    public static Specification<Car> hasBrand(List<String> brands) {
        return specify(brands, "brand");
    }

    public static Specification<Car> hasTransmission(List<String> transmissions) {
        return specify(transmissions, "transmission");
    }

    private static Specification<Car> specify(List<String> field, String queryField) {
        return (root, query, criteriaBuilder) -> {
            if (field == null || field.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            List<Predicate> predicates = field.stream()
                    .map(q -> criteriaBuilder.like(
                            criteriaBuilder.lower(root.get(queryField)),
                            "%" + q.toLowerCase() + "%"))
                    .toList();

            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
    }
}
