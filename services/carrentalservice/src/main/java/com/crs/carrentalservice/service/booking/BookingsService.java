package com.crs.carrentalservice.service.booking;

import com.crs.carrentalservice.entity.VehicleBooking;
import com.crs.carrentalservice.enums.BookingStatus;
import com.crs.carrentalservice.enums.DiscountType;
import com.crs.carrentalservice.exceptions.VehicleNotFoundException;
import com.crs.carrentalservice.repository.VehicleBookingsRepository;
import com.crs.carrentalservice.requests.CheckOutRequest;
import com.crs.carrentalservice.requests.VehicleRequest;
import com.crs.carrentalservice.response.BookingCostResponse;
import com.crs.carrentalservice.response.EstimatedCostResponse;
import com.crs.carrentalservice.response.PromotionResponse;
import com.crs.carrentalservice.restclient.UserManagementServiceClient;
import com.crs.carrentalservice.restclient.VehicleServiceClient;
import com.crs.carrentalservice.security.SecurityUser;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.crs.carrentalservice.constants.StringConstants.MISSING_BOOKING;

@RequiredArgsConstructor
@Service
public class BookingsService {
    private final VehicleServiceClient vehicleServiceClient;
    private final VehicleBookingsRepository bookingsRepository;
    private final UserManagementServiceClient userManagementServiceClient;
    BigDecimal bookingCharge;


    public EstimatedCostResponse getEstimatedCost(CheckOutRequest checkOutRequest) {
        BookingCostResponse result = getBookingCost(checkOutRequest);
        return new EstimatedCostResponse(
                result.baseCost(),
                result.taxAmount(),
                result.totalEstimatedCost(),
                result.rentalDuration(),
                result.discountValue().toString(),
                result.taxAmount().doubleValue(),
                result.securityDeposit()
        );
    }

    public void initiateBooking(CheckOutRequest checkOutRequest, SecurityUser securityUser) {
        var costSummary = getBookingCost(checkOutRequest);
        vehicleServiceClient.getVehicleInfo(checkOutRequest.vehicleId());
        VehicleBooking bookings = VehicleBooking.builder()
                .bookingStatus(BookingStatus.PENDING)
                .rentalCompanyId(costSummary.companyId())
                .vehicleName(costSummary.vehicleName())
                .customerName(securityUser.email())
                .customerId(securityUser.userId())
                .vehicleId(costSummary.vehicleId())
                .vehicleImageUrl(costSummary.vehicleImageUrl())
                .startDate(checkOutRequest.startDate())
                .endDate(checkOutRequest.endDate())
                .securityDeposit(costSummary.securityDeposit())
                .totalCost(costSummary.totalEstimatedCost())
                .licensePlate(costSummary.licensePlate())
                .transactionReference(UUID.randomUUID().toString())
                .build();
        bookingsRepository.save(bookings);

    }


    public List<VehicleBooking> getAllBookings() {
        return bookingsRepository.findAll();
    }


    public VehicleBooking getSingleBooking(Long bookingId) {
        var optionalBooking = bookingsRepository.findById(bookingId);
        if (optionalBooking.isEmpty()) {
            throw new EntityNotFoundException(MISSING_BOOKING);
        }
        return optionalBooking.get();

    }

    private BookingCostResponse getBookingCost(CheckOutRequest checkOutRequest) {
        int rentalDuration = (int) ChronoUnit.DAYS.between(checkOutRequest.startDate(), checkOutRequest.endDate());
        if (rentalDuration <= 0) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        VehicleRequest vehicleInfo = vehicleServiceClient.getVehicleInfo(checkOutRequest.vehicleId())
                .orElseThrow(() -> new VehicleNotFoundException("vehicle info not  found for vehicle with ID:" + checkOutRequest.vehicleId()));

        Optional<PromotionResponse> promotionResponse = userManagementServiceClient
                .getPromotionInfo(vehicleInfo.outletId(), vehicleInfo.dailyRate().multiply(new BigDecimal(rentalDuration)));

        BigDecimal dailyRate = vehicleInfo.dailyRate();
        double taxRate = promotionResponse.map(PromotionResponse::companyTaxRate).orElse(BigDecimal.ZERO).doubleValue();
        String vehicleName = vehicleInfo.brand() + " " + vehicleInfo.model() + " " + vehicleInfo.year();
        Long vehicleId = vehicleInfo.carId();
        String vehicleImageUrl = vehicleInfo.imageUrl();
        BigDecimal rentalDurationDecimal = new BigDecimal(rentalDuration);
        BigDecimal baseCost = dailyRate.multiply(rentalDurationDecimal);
        Long companyId = promotionResponse.map(PromotionResponse::companyId).orElseThrow();
        bookingCharge = promotionResponse.map(response ->
                calculateDiscount(response.discountValue(),
                        response.minimumBookingAmount(), response.maximumDiscountAmount(),
                        baseCost, response.discountType())).orElse(baseCost);
        BigDecimal taxAmount = bookingCharge.multiply(BigDecimal.valueOf(taxRate / 100));
        BigDecimal securityDeposit = baseCost.multiply(new BigDecimal(2));
        BigDecimal totalEstimatedCost = bookingCharge.add(taxAmount).add(securityDeposit);
        String pickupLocation = promotionResponse.map(PromotionResponse::outletLocationName)
                .orElse(vehicleInfo.locationName());
        String licensePlate = vehicleInfo.licensePlate();
        return new BookingCostResponse(rentalDuration, baseCost, taxAmount, totalEstimatedCost,
                vehicleName, pickupLocation, vehicleImageUrl, securityDeposit,
                licensePlate, promotionResponse.map(PromotionResponse::discountValue).orElse(BigDecimal.ZERO),
                companyId, vehicleId);
    }


    private BigDecimal calculateDiscount(BigDecimal discountValue, BigDecimal minimumBookingAmount,
                                         BigDecimal maximumDiscountAmount,
                                         BigDecimal baseCost, String discountType) {

        if (discountValue == null || minimumBookingAmount == null || maximumDiscountAmount == null || discountType == null) {

            return baseCost;
        }
        if (baseCost.compareTo(minimumBookingAmount) < 0) {
            return baseCost;
        }
        if (DiscountType.PERCENTAGE.name().equals(discountType)) {
            BigDecimal discountInPercentage = discountValue.divide(new BigDecimal(100), RoundingMode.HALF_DOWN);
            var discountThreshold = (discountInPercentage.multiply(baseCost)).min(maximumDiscountAmount);
            return baseCost.subtract(discountThreshold);
        }
        return baseCost.subtract(discountValue);
    }

}
