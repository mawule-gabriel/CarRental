package com.crs.carrentalservice.service.payment;

import com.crs.carrentalservice.entity.VehicleBooking;
import com.crs.carrentalservice.enums.BookingStatus;
import com.crs.carrentalservice.event.BookingCompleteEvent;
import com.crs.carrentalservice.exceptions.BadTransactionException;
import com.crs.carrentalservice.exceptions.InitializeTransactionException;
import com.crs.carrentalservice.exceptions.InvalidSignatureException;
import com.crs.carrentalservice.exceptions.WebhookException;
import com.crs.carrentalservice.repository.VehicleBookingsRepository;
import com.crs.carrentalservice.util.HmacGenerator;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.crs.carrentalservice.constants.StringConstants.*;
import static java.math.MathContext.DECIMAL128;

@Service
public class PaymentService {
    private final VehicleBookingsRepository bookingsRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final RestTemplate restTemplate;
    Logger logger = LoggerFactory.getLogger(PaymentService.class);
    @Value("${app.paystack-url}")
    private String payStackApi;
    @Value("${app.api-key}")
    private String apiKey;
    @Value("${app.callback-url}")
    private String callbackUrl;
    @Value("${app.secret-key}")
    private String paystackSecret;

    public PaymentService(ApplicationEventPublisher applicationEventPublisher,
                          VehicleBookingsRepository bookingsRepository,
                          @Qualifier("externalRestTemplate") RestTemplate restTemplate) {
        this.applicationEventPublisher = applicationEventPublisher;
        this.bookingsRepository = bookingsRepository;
        this.restTemplate = restTemplate;
    }

    public Map<String, String> initializeTransactionForBooking(Long bookingId) {

        Optional<VehicleBooking> vehicleBookings = bookingsRepository.findById(bookingId);

        if (vehicleBookings.isEmpty()) {
            throw new EntityNotFoundException("booking not found");
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("email", vehicleBookings.get().getCustomerName());
        requestBody.put("amount", vehicleBookings.get().getTotalCost().multiply(new BigDecimal(100)));
        requestBody.put("reference", vehicleBookings.get().getTransactionReference());
        requestBody.put("callback_url", callbackUrl);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    payStackApi,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            if (root.get("status").asBoolean()) {
                String paystackAuthorizationUrl = root.get("data").get("authorization_url").asText();
                return Map.of("redirectUrl", paystackAuthorizationUrl);
            } else {
                throw new InitializeTransactionException("failed to initialize transaction" + root.get("message"));
            }
        } catch (RestClientException | JacksonException e) {
            throw new InitializeTransactionException("failed to process request" + e.getMessage());
        }

    }

    public void handlePaystackWebHook(String payload, String signature) {
        String computedHash = HmacGenerator.generateHmacSignature(payload, paystackSecret);
        if (!computedHash.equals(signature)) {
            throw new InvalidSignatureException(INVALID_SIGNATURE);
        }
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(payload);
            String event = jsonNode.get("event").asText();
            if (TRANSACTION_SUCCESSFUL.equals(event)) {
                logger.info("transaction was successful");
                JsonNode dataNode = jsonNode.get("data");
                BigDecimal amount = dataNode.get("amount").decimalValue();
                String paymentMethod = dataNode.get("channel").asText();
                String reference = dataNode.get("reference").asText();
                if (!reference.isEmpty()) {
                    logger.info(reference);
                    Optional<VehicleBooking> optionalBooking = bookingsRepository.findByTransactionReference(reference);
                    if (optionalBooking.isEmpty()) {
                        logger.info("booking cannot be found");
                        throw new EntityNotFoundException(MISSING_BOOKING);
                    }
                    var booking = optionalBooking.get();
                    if (amount.divide(new BigDecimal(100), DECIMAL128).compareTo(booking.getTotalCost()) != 0) {
                        throw new BadTransactionException(BAD_TRANSACTION);
                    }
                    booking.setBookingStatus(BookingStatus.CONFIRMED);
                    bookingsRepository.save(booking);
                    bookingsRepository.flush();
                    applicationEventPublisher.publishEvent(new BookingCompleteEvent(booking, paymentMethod));
                }
            } else {
                logger.info("charge failed");
            }

        } catch (Exception e) {
            throw new WebhookException("failed to handle webhook" + e.getMessage());

        }
    }

}
