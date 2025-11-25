package com.crs.carrentalservice.response;

import java.math.BigDecimal;

public record EstimatedCostResponse(

        BigDecimal baseCost,
        BigDecimal taxesAndFees,
        BigDecimal totalEstimatedCost,
        int rentalDuration,
        String discountValue,
        double taxAmount,
        BigDecimal securityDeposit


) {


}
