package com.crs.authservice.controller;

import com.crs.authservice.request.*;
import com.crs.authservice.response.LoginResponse;
import com.crs.authservice.service.auth.AuthenticationService;
import com.crs.authservice.service.registration.BusinessRegistration;
import com.crs.authservice.service.registration.CustomerRegistration;
import com.crs.authservice.service.registration.EmployeeRegistration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.security.Principal;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/")
@Tag(name = "Authentication & Registration", description = "Endpoints for user registration, login, and password management.")
public class AuthController {
    @Value("${app.redirect-url}")
    private String redirectPage;

    @Value("${app.frontend-reset-url}")
    private String resetPage;
    private final EmployeeRegistration employeeRegistration;
    private final BusinessRegistration businessRegistration;
    private final CustomerRegistration customerRegistration;
    private final AuthenticationService authenticationService;


    @Operation(summary = "Register a new employee account", description = "Creates a new employee user and sends an email with a temporary password. Requires admin privileges.")
    @ApiResponse(responseCode = "201", description = "Employee account created successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid request payload or role does not exist.")
    @ApiResponse(responseCode = "409", description = "An employee with the given email already exists.")
    @PostMapping("account/employees")
    public ResponseEntity<Void> registerEmployee(@Validated @RequestBody EmployeeRegistrationRequest employeeRegistrationRequest) {
        employeeRegistration.registerAccount(employeeRegistrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @Operation(summary = "Register a new customer account", description = "Creates a new customer, uploads an optional driver's license, and sends a verification email.")
    @ApiResponse(responseCode = "201", description = "Customer account registered. A confirmation email has been sent.")
    @ApiResponse(responseCode = "400", description = "Invalid customer data provided.")
    @ApiResponse(responseCode = "409", description = "A user with this email already exists.")
    @PostMapping(value = "auth/customers", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> registerCustomer(
            @Parameter(description = "JSON object with customer registration details.", required = true) @Validated @RequestPart("customerData") CustomerRegistrationRequest customerRegistrationRequest,
            @Parameter(description = "Optional driver's license file.") @RequestPart(name = "licenseFile", required = false) MultipartFile licenseFile
    ) {
        customerRegistration.registerAccount(customerRegistrationRequest, licenseFile);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @Operation(summary = "Register a new business account", description = "Creates a new business, uploads required documents, and sends a verification email.")
    @ApiResponse(responseCode = "201", description = "Business account registered. A confirmation email has been sent.")
    @ApiResponse(responseCode = "400", description = "Invalid business data or missing files.")
    @ApiResponse(responseCode = "409", description = "A user with this email already exists.")
    @PostMapping(value = "auth/businesses", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> registerBusiness(
            @Parameter(description = "JSON object with business registration details.", required = true) @Validated @RequestPart("businessData") BusinessRegistrationRequest businessRegistrationRequest,
            @Parameter(description = "Business registration document.", required = true) @RequestPart("registrationDoc") MultipartFile registrationDocument,
            @Parameter(description = "Logo of the business.", required = true) @RequestPart("BusinessLogo") MultipartFile businessLogo
    ) {
        businessRegistration.registerAccount(businessRegistrationRequest, registrationDocument, businessLogo);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @Operation(summary = "Confirm account registration", description = "Verifies a user's account using the token sent to their email. On success, redirects to the main application page.")
    @ApiResponse(responseCode = "302", description = "Account verified successfully, redirecting.")
    @ApiResponse(responseCode = "400", description = "Invalid or expired token. A new token may have been sent.")
    @GetMapping("auth/confirmations")
    public ResponseEntity<Void> confirmAccountRegistration(
            @Parameter(description = "The verification token from the confirmation email.", required = true) @RequestParam("token") String token
    ) {
        authenticationService.confirmRegistration(token);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(redirectPage)).build();
    }


    @Operation(summary = "User login", description = "Authenticates a user and returns a JWT token upon success.")
    @ApiResponse(responseCode = "200", description = "Login successful.", content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    @ApiResponse(responseCode = "401", description = "Authentication failed: invalid credentials.")
    @ApiResponse(responseCode = "403", description = "Account not enabled or initial password reset is required.")
    @PostMapping("auth/login")
    public ResponseEntity<LoginResponse> login(@Validated @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok().body(authenticationService.login(loginRequest));
    }


    @Operation(summary = "Set initial password for employees", description = "Allows an employee to set their password for the first time using the temporary one.")
    @ApiResponse(responseCode = "202", description = "Password has been set successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid temporary password.")
    @PostMapping("auth/employees/initial-password")
    public ResponseEntity<Void> setInitialPasswordForEmployees(@RequestBody EmployeeInitialPasswordRequest request) {
        authenticationService.setInitialPasswordForEmployees(request);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Initiate password reset", description = "Sends a password reset link to the user's email address if the account exists.")
    @ApiResponse(responseCode = "200", description = "If a user with the email exists, a password reset email has been sent.")
    @ApiResponse(responseCode = "404", description = "User with the specified email not found.")
    @PostMapping("auth/password-resets")
    public ResponseEntity<Void> initiatePasswordReset(
            @Parameter(description = "The email address of the user who forgot their password.", required = true) @RequestParam("email") String email
    ) {
        authenticationService.forgotPassword(email);
        return ResponseEntity.ok().build();
    }


    @Operation(summary = "Verify password reset token", description = "Checks if the provided password reset token is valid and not expired. Redirects to the frontend password reset page on success.")
    @ApiResponse(responseCode = "302", description = "Token is valid, redirecting.")
    @ApiResponse(responseCode = "400", description = "Token is invalid or expired.")
    @GetMapping("auth/password-resets/token")
    public ResponseEntity<Void> verifyResetPasswordToken(
            @Parameter(description = "The password reset token to verify.", required = true) @RequestParam("token") String token
    ) {
        authenticationService.verifyResetToken(token);
        String redirect = resetPage + "?token=" + token;
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(redirect)).build();
    }


    @Operation(summary = "Reset forgotten password", description = "Sets a new password using a valid reset token.")
    @ApiResponse(responseCode = "200", description = "Password has been reset successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid or expired reset token, or passwords do not match.")
    @PutMapping("auth/password-resets")
    public ResponseEntity<Void> resetForgottenPassword(@RequestBody @Validated ResetPasswordRequest request) {
        authenticationService.resetForgottenPassword(request);
        return ResponseEntity.ok().build();
    }


    @Operation(summary = "Update account password", description = "Allows a logged-in user to change their current password.")
    @ApiResponse(responseCode = "202", description = "Password update request accepted.")
    @ApiResponse(responseCode = "400", description = "The old password provided is incorrect.")
    @ApiResponse(responseCode = "401", description = "User is not authenticated.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("auth/account/password-updates")
    public ResponseEntity<Void> updateAccountPassword(
            @RequestBody @Validated UpdatePasswordRequest request,
            @Parameter(hidden = true) Principal principal
    ) {
        authenticationService.updatePassword(request, principal);
        return ResponseEntity.accepted().build();
    }


    @Operation(summary = "Check if email exists", description = "Verifies if a user account with the given email already exists.")
    @ApiResponse(responseCode = "200", description = "Email is available and does not exist.")
    @ApiResponse(responseCode = "409", description = "Email already exists.")
    @PostMapping("auth/email/checks")
    public ResponseEntity<Void> checkEmailExistence(
            @Parameter(description = "The email to check for existence.", required = true) @RequestParam String email
    ) {
        authenticationService.checkEmailExistence(email);
        return ResponseEntity.ok().build();
    }
}