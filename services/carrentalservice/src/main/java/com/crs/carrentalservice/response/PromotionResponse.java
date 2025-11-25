package com.crs.carrentalservice.response;

import java.math.BigDecimal;

public record PromotionResponse(
        double outletLatitude,
        double outletLongitude,
        String outletLocationName,
        Long companyId,
        BigDecimal companyTaxRate,
        String discountType,
        BigDecimal discountValue,
        BigDecimal maximumDiscountAmount,
        BigDecimal minimumBookingAmount
) {
}





