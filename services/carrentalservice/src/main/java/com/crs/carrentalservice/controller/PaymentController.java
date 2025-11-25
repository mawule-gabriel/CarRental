package com.crs.carrentalservice.controller;

import com.crs.carrentalservice.service.payment.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.crs.carrentalservice.constants.StringConstants.PAYSTACK_SIGNATURE;

/**
 * REST controller for handling payment processing via Paystack.
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("api/v1/payment")
@Tag(name = "Payment Processing", description = "Endpoints for handling payment transactions")
public class PaymentController {
    private final PaymentService paymentService;

    /**
     * Handles incoming webhook events from Paystack.
     * Verifies the signature and processes the event payload.
     *
     * @param payload   The raw JSON payload from the webhook request body.
     * @param signature The Paystack signature from the request header for verification.
     * @return A response entity with status 202 (Accepted) if the request is being processed.
     */
    @PostMapping("/webhook/url")
    @Operation(summary = "Handle Paystack Webhook Events", description = "Listens for and processes webhook events from Paystack, such as successful transactions.")
    @ApiResponse(responseCode = "202", description = "Webhook event accepted for processing.")
    @ApiResponse(responseCode = "400", description = "Invalid payload or signature.")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @Parameter(description = "The HMAC-SHA512 signature sent by Paystack.", required = true) @RequestHeader(PAYSTACK_SIGNATURE) String signature) {
        paymentService.handlePaystackWebHook(payload, signature);
        return ResponseEntity.accepted().build();
    }

    /**
     * Initializes a payment transaction for a specific booking.
     *
     * @param bookingId The ID of the booking to process payment for.
     * @return A map containing the redirect URL for the payment page.
     */
    @PostMapping("/transaction/initiate/{bookingId}")
    @Operation(summary = "Initiate a Payment Transaction for a Booking", description = "Generates a Paystack payment link for a given booking ID.")
    @ApiResponse(responseCode = "200", description = "Transaction initialized successfully, redirect URL provided.")
    @ApiResponse(responseCode = "404", description = "Booking with the specified ID not found.")
    public ResponseEntity<Map<String, String>> initiateTransaction(@PathVariable Long bookingId) {
        return ResponseEntity.ok(paymentService.initializeTransactionForBooking(bookingId));
    }
}