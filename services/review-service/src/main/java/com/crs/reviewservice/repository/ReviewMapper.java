package com.crs.reviewservice.repository;

import com.crs.reviewservice.dto.UpdateReviewRequest;
import com.crs.reviewservice.entity.Review;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateReviewFromRequest(UpdateReviewRequest request, @MappingTarget Review review);
}