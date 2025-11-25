package com.crs.reviewservice.util;

public class CustomMessages {

    private CustomMessages() {}

    public static final String REVIEW_NOT_FOUND = "Review does not exist";
    public static final String REVIEW_CREATION_FAILED = "Failed to create review";
    public static final String REVIEW_REPLY_SUCCESS = "Reply added successfully";
    public static final String REVIEW_REPLY_FAILED = "Failed to add reply";

    public static final String CUSTOMER_ID_REQUIRED = "Customer ID is required";
    public static final String CUSTOMER_ID_POSITIVE = "Customer ID must be positive";

    public static final String BOOKING_ID_REQUIRED = "Booking ID is required";
    public static final String BOOKING_ID_POSITIVE = "Booking ID must be positive";

    public static final String DATE_REQUIRED = "Date is required";

    public static final String RATING_REQUIRED = "Rating is required";
    public static final String RATING_MIN = "Rating must be at least 1";
    public static final String RATING_MAX = "Rating must be at most 5";

    public static final String FEEDBACK_TOO_LONG = "Feedback must not exceed 1000 characters";

    public static final String PHOTO_MUST_BE_VALID = "Photo must be a valid image file (jpg, jpeg, png, gif)";
    public static final String UNAUTHORIZED_ACTION = "You do not have permission to perform this action";

    public static final String INVALID_OR_INCOMPLETE_BOOKING = "Invalid or incomplete booking for review";
    public static final String UPDATE_TIME_ELAPSED = "Review can only be updated after 3 days of creation";
    public static final String REVIEW_DELETED_SUCCESS = "Review deleted successfully";
    public static final String REVIEW_LIKED_SUCCESS = "Review liked successfully";
}

