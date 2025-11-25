package com.crs.carrentalservice.listener;

import com.crs.carrentalservice.entity.DamagedDeposit;
import com.crs.carrentalservice.entity.Transaction;
import com.crs.carrentalservice.event.BookingCompleteEvent;
import com.crs.carrentalservice.repository.DamagedDepositRepository;
import com.crs.carrentalservice.repository.TransactionsRepository;
import com.crs.carrentalservice.requests.BookingEmailDetails;
import com.crs.carrentalservice.service.email.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static com.crs.carrentalservice.constants.StringConstants.BOOKING_SUBJECT;
import static com.crs.carrentalservice.constants.StringConstants.BOOKING_TEMPLATE;
import static com.crs.carrentalservice.enums.TransactionStatus.COMPLETED;

@Component
@RequiredArgsConstructor
@Async
public class BookingCompleteListener implements ApplicationListener<BookingCompleteEvent> {
    private final TransactionsRepository transactionsRepository;
    private final DamagedDepositRepository damagedDepositRepository;
    private final EmailService emailService;

    @Override
    public void onApplicationEvent(BookingCompleteEvent event) {
        var booking = event.getVehicleBooking();
        String paymentMethod = event.getPaymentMethod();
        Transaction transaction = new Transaction();
        transaction.setBooking(booking);
        transaction.setCustomerEmail(booking.getCustomerEmail());
        transaction.setPaymentAmount(booking.getTotalCost());
        transaction.setStatus(COMPLETED);
        transaction.setMethod(paymentMethod);
        transaction.setTransactionDate(LocalDateTime.now());
        transactionsRepository.save(transaction);
        DamagedDeposit damagedDeposit = DamagedDeposit.builder()
                .booking(booking)
                .customer(booking.getCustomerEmail())
                .returnDate(booking.getEndDate())
                .depositedAmount(booking.getSecurityDeposit())
                .build();
        damagedDepositRepository.save(damagedDeposit);

        BookingEmailDetails bookingEmailDetails = new BookingEmailDetails(
                booking.getPublicId(),
                booking.getCustomerName(),
                BOOKING_SUBJECT,
                booking.getLicensePlate(),
                String.valueOf(booking.getPickupLocation()),
                String.valueOf(booking.getStartDate()),
                String.valueOf(booking.getEndDate()),
                String.valueOf(booking.getTotalCost().abs()),
                String.valueOf(ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate())),
                booking.getVehicleName(),
                BOOKING_TEMPLATE
        );
        emailService.sendEmail(bookingEmailDetails);

    }
}
