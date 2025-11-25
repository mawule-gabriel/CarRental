package com.crs.usermanagementservice.dto;

import com.crs.usermanagementservice.enums.DiscountType;

import java.math.BigDecimal;

public record CompanyPromotionDto(
        double outletLatitude,
        double outletLongitude,
        String outletLocationName,
        Long companyId,
        BigDecimal companyTaxRate,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal maximumDiscountAmount,
        BigDecimal minimumBookingAmount
) {
}




