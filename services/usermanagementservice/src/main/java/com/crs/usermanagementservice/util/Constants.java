package com.crs.usermanagementservice.util;

public final class Constants {

    public static final String COMPANY_NOT_FOUND = "Company not found with ID: {}";
    public static final String OUTLET_NOT_FOUND_OR_NOT_BELONG = "Outlet not found or doesn't belong to this company";
    public static final String ADMIN_UNAUTHORIZED = "Admin is not authorized to access this company";
    public static final String BUSINESS_VERIFICATION_NOT_FOUND = "Business verification not found";
    public static final String COMPANY_NOT_VERIFIED = "Company not verified";
    public static final String CUSTOMER_LICENSE_NOT_FOUND = "Customer license not found";
    public static final String NO_OUTLETS_FOUND = "No outlets found for company ID";
    public static final String USER_NOT_FOUND = "User with ID not found";
    public static final String USER_NOT_FOUND_BY_EMAIL = "User with email not found";
    public static final String UNAUTHORIZED_ACCESS = "UNAUTHORIZED_ACCESS";
    public static final String INTERNAL_SERVER_ERROR = "Internal Server Error";
    public static final String BAD_REQUEST_MESSAGE = "Bad Request";
    public static final String BUSINESS_NOT_VERIFIED = "Business must be verified to update policies";
    public static final String COMPANY_NOT_FOUND_OR_NOT_VERIFIED = "Company not found or not verified";
    public static final String COMPANY_ID_NOT_FOUND_IN_CONTEXT = "Company ID not found in user context";
    public static final String UNAUTHORIZED_ACCESS_ATTEMPT = "Unauthorized access attempt by user {} for company ID: {}";
    public static final String POLICY_UPDATE_UNVERIFIED = "Policy update attempt for unverified business: Company ID {}";
    public static final String ACCESS_UNVERIFIED_COMPANY = "Attempt to access details of unverified company: {}";

    public static final String COMPANY_CREATION_QUEUE = "company-creation-queue";
    public static final String CUSTOMER_QUEUE = "customer-queue";
    public static final String EMPLOYEE_INVITE_QUEUE = "employee-invite-queue";
    public static final String EMAIL_VERIFICATION_QUEUE = "email-verification-queue";
    public static final String CUSTOMER_LICENSE_APPROVAL_QUEUE = "customer-license-approval-queue";
    public static final String COMPANY_VERIFICATION_QUEUE = "company-info-queue";
    public static final String EMPLOYEE_OUTLET_AUTH_QUEUE = "employee-outlet-auth-queue";
    public static final String COMPANY_DELETION_QUEUE = "company-deletion-queue";
    public static final String OUTLET_DEACTIVATION_QUEUE = "outlet-deactivation-queue";
    public static final String EMPLOYEE_DELETION_QUEUE = "employee-deletion-queue";

    public static final String COMPANY_CREATION_SUBJECT = "Company Creation Successful";
    public static final String BUSINESS_VERIFICATION_SUBJECT = "Business Verification Status";
    public static final String CUSTOMER_LICENSE_SUBJECT = "Driver's License Verification Status";

    public static final String COMPANY_CREATION_TEMPLATE = "COMPANY_CREATION";
    public static final String BUSINESS_VERIFICATION_APPROVED_TEMPLATE = "BUSINESS_VERIFICATION_APPROVED";
    public static final String BUSINESS_VERIFICATION_REJECTED_TEMPLATE = "BUSINESS_VERIFICATION_REJECTED";
    public static final String CUSTOMER_LICENSE_APPROVED_TEMPLATE = "CUSTOMER_LICENSE_APPROVED";
    public static final String CUSTOMER_LICENSE_REJECTED_TEMPLATE = "CUSTOMER_LICENSE_REJECTED";
    public static final String EMAIL_VERIFICATION_COMPLETE_TEMPLATE = "EMAIL_VERIFICATION_COMPLETE";
    public static final String CUSTOMER_EMAIL_VERIFICATION_COMPLETE_TEMPLATE = "CUSTOMER_EMAIL_VERIFICATION_COMPLETE";

    public static final int MAX_VERIFICATION_ATTEMPTS = 3;
    public static final String MAX_ATTEMPTS_REACHED = "Maximum number of verification attempts reached";
    public static final String ALREADY_APPROVED = "Business verification is already approved and cannot be updated";
    public static final String BUSINESS_VERIFICATION_RESUBMISSION_TEMPLATE = "BUSINESS_VERIFICATION_RESUBMISSION_TEMPLATE";
    public static final String BUSINESS_VERIFICATION_FINAL_REJECTION_TEMPLATE = "BUSINESS_VERIFICATION_FINAL_REJECTION";

    public static final String BUSINESS_VERIFICATION_ID_FIELD = "businessverificationid";
    public static final String ROLE_SUPERADMIN = "ROLE_SUPERADMIN";
    public static final String UNAUTHORIZED_BUSINESS_VERIFICATION_ACCESS = "Unauthorized access attempt to business verifications by user: {}";
    public static final String DEFAULT_SORT_FIELD = "createdAt";
    public static final String WEBCLIENT_ERROR_MESSAGE = "Service is currently unavailable. Please try again later";
    public static final String FAILED_TO_FETCH_AVERAGE_RATING = "Failed to fetch average rating for company ";

    public static final String PROFILE_PICTURE_EMPTY = "Profile picture file cannot be empty";
    public static final String PROFILE_PICTURE_INVALID_TYPE = "File must be an image";
    public static final String FILE_SIZE_EXCEED = "File size cannot exceed 5MB";


    private Constants() {
    }
}
