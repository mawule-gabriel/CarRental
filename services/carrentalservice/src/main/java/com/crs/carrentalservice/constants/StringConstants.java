package com.crs.carrentalservice.constants;

public class StringConstants {

    public static final String PAYSTACK_SIGNATURE = "x-paystack-signature";
    public static final String INVALID_SIGNATURE = "signature is invalid";
    public static final String TRANSACTION_SUCCESSFUL = "charge.success";
    public static final String TRANSACTION_FAILED = "charge.failed";
    public static final String BAD_TRANSACTION = "invalid transaction";
    public static final String MISSING_BOOKING = "booking not found ";
    public static final String BOOKING_TEMPLATE = "BOOKING";
    public static final String BOOKING_SUBJECT = " Booking Confirmation";
    public static final String STATUS = "status";
    public static final String ERROR = "error";
    public static final String MESSAGE = "message";
    public static final String BAD_REQUEST = "Bad request";
    public static final String HMAC_GENERATION_FAILED = "Failed to generate HMAC signature";


    private StringConstants() {
    }
}
