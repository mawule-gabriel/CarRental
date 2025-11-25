package com.crs.usermanagementservice.dto;

import com.crs.usermanagementservice.entity.Promotion;
import com.crs.usermanagementservice.enums.DiscountType;
import com.crs.usermanagementservice.enums.PromotionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Promotion response.
 * This DTO is used to transfer promotion data from the service layer to the controller layer.
 */
public record PromotionResponseDTO(
        Long promotionId,
        Long companyId,
        String title,
        String description,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minimumBookingAmount,
        BigDecimal maximumDiscountAmount,
        LocalDateTime startDate,
        LocalDateTime endDate,
        PromotionStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /**
     * Converts a Promotion entity to a PromotionResponseDTO.
     *
     * @param promotion the Promotion entity to convert
     * @return a PromotionResponseDTO containing the promotion data
     */
    public static PromotionResponseDTO fromPromotion(Promotion promotion) {
        return new PromotionResponseDTO(
                promotion.getPromotionId(),
                promotion.getCompany().getCompanyid(),
                promotion.getTitle(),
                promotion.getDescription(),
                promotion.getDiscountType(),
                promotion.getDiscountValue(),
                promotion.getMinimumBookingAmount(),
                promotion.getMaximumDiscountAmount(),
                promotion.getStartDate(),
                promotion.getEndDate(),
                promotion.getStatus(),
                promotion.getCreatedAt(),
                promotion.getUpdatedAt()
        );
    }
}