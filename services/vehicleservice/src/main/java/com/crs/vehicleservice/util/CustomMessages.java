package com.crs.vehicleservice.util;

public class CustomMessages {
    private CustomMessages() {
    }

    public static final String PHOTO_MUST_BE_VALID = "Photo must be a valid image file (jpg, jpeg, png, gif)";
    public static final String PHOTO_UPLOAD_SUCCESS = "Photo uploaded successfully";
    public static final String PHOTO_UPLOAD_FAILED = "Photo upload failed";

    public static final String OUTLET_CANNOT_BE_NULL = "Outlet cannot be null";
    public static final String CAR_CREATED_SUCCESS = "Car added to fleet successfully";
    public static final String CAR_CREATION_FAILED = "Could not add car to fleet";
    public static final String CAR_DELETED_SUCCESS = "Car deleted from fleet successfully";
    public static final String CAR_NOT_FOUND = "Car with this id not found";
    public static final String NOT_NULL_MSG = "Field cannot be null";
    public static final String NOT_BLANK_MSG = "Field cannot be blank or null";
    public static final String INVALID_DATE = "Scheduled date must be in the future";

    public static final String MAINTENANCE_CREATED_SUCCESS = "Maintenance record created successfully";
    public static final String MAINTENANCE_NOT_FOUND = "Maintenance not found";
    public static final String MAINTENANCE_COMPLETE = "Maintenance completed";
    public static final String MAINTENANCE_CANCELLED = "Maintenance cancelled";

    public static final String UTILITY_CLASS_INSTANTIATE_ERROR = "Utility class should not be instantiated";
    public static final String IMAGE_DELETE_SUCCESS = "Image deleted successfully from car";
    public static final String NO_IMAGES_FOUND = "No images found for the car";
    public static final String NO_IMAGES_PROVIDED = "No images provided for deletion";
    public static final String IMAGES_NOT_FOUND = "One or more images not found in car's images";
    public static final String RESTRICTED_ACTION = "You do not have permission to perform this action. Please contact your administrator if you believe this is an error.";

    public static final String WEBCLIENT_ERROR_MESSAGE = "An error occurred while processing the request. Please try again later.";
    public static final String FAILED_TO_FETCH_AVERAGE_RATING = "Failed to fetch average rating for car: ";
    public static final String FAILED_TO_FETCH_OUTLET_ID = "Failed to fetch outletIds for company ";
    public static final String FAILED_TO_FETCH_COMPANIES = "Failed to fetch companies with these cars. Please try again later.";
    public static final String FAILED_TO_FETCH_OUTLET_LOCATION = "Failed to fetch outlet location for outlet: ";
}
