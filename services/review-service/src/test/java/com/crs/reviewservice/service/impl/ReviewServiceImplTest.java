package com.crs.reviewservice.service.impl;

import com.crs.reviewservice.dto.*;
import com.crs.reviewservice.entity.Review;
import com.crs.reviewservice.exception.NotFoundException;
import com.crs.reviewservice.exception.ReviewCreationException;
import com.crs.reviewservice.exception.UnauthorizedException;
import com.crs.reviewservice.repository.ReviewMapper;
import com.crs.reviewservice.repository.ReviewRepository;
import com.crs.reviewservice.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReviewServiceImplTest {

   @Mock
   private ReviewRepository reviewRepository;

   @Mock
   private WebClient webClient;

   @Mock
   private ReviewMapper reviewMapper;

   @Mock
   private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

   @Mock
   private WebClient.ResponseSpec responseSpec;

   @Mock
   private Mono<BookingDetailsResponse> bookingMono;

   private ReviewServiceImpl reviewService;

   @Mock
   private Pageable pageable;

   @BeforeEach
   void setUp() {
      MockitoAnnotations.openMocks(this);
      reviewService = new ReviewServiceImpl(reviewRepository, webClient, reviewMapper);
   }

   @Test
   void testCreateReviewSuccess() {
      Long bookingId = 1L;
      Long userId = 100L;
      Long outletId = 300L;
      Long companyId = 400L;
      String feedback = "Great service!";
      int rating = 5;
      CreateReviewRequest request = new CreateReviewRequest(bookingId, null, rating, feedback);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, userId, companyId, "user@example.com", authorities);
      BookingDetailsResponse bookingResponse = testBookingDetails();
      when(webClient.get()).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.uri("/bookings/{reservationId}/details", bookingId)).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(responseSpec.bodyToMono(BookingDetailsResponse.class)).thenReturn(bookingMono);
      when(bookingMono.block()).thenReturn(bookingResponse);
      ReviewResponse result = reviewService.createReview(request, user);
      assertThat(result, is(notNullValue()));
      verify(reviewRepository, atLeast(1)).save(any(Review.class));
   }

   @Test
   void testCreateReviewWithNullBooking() {
      Long bookingId = 1L;
      Long customerId = 100L;
      Long outletId = 300L;
      Long companyId = 400L;
      String feedback = "Great service!";
      Integer rating = 5;
      CreateReviewRequest request = new CreateReviewRequest(bookingId, null, rating, feedback);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, customerId, companyId, "user@example.com", authorities);
      when(webClient.get()).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.uri("/bookings/{reservationId}/details", bookingId)).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(responseSpec.bodyToMono(BookingDetailsResponse.class)).thenReturn(bookingMono);
      when(bookingMono.block()).thenReturn(null);
      assertThrows(ReviewCreationException.class, () -> reviewService.createReview(request, user));
   }

   @Test
   void testCreateReviewWithWrongCustomer() {
      Long bookingId = 1L;
      Long customerId = 100L;
      Long differentCustomerId = 999L;
      Long outletId = 300L;
      Long companyId = 400L;
      String feedback = "Great service!";
      Integer rating = 5;
      CreateReviewRequest request = new CreateReviewRequest(bookingId, null, rating, feedback);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, customerId, companyId, "user@example.com", authorities);
      BookingDetailsResponse bookingResponse = BookingDetailsResponse.builder()
              .customerId(differentCustomerId)
              .carId(200L)
              .outletId(300L)
              .companyId(400L)
              .customerName("John Doe")
              .carModel("Toyota Camry")
              .profilePictureUrl("https://example.com/profile.jpg")
              .bookingStatus("COMPLETED")
              .build();
      when(webClient.get()).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.uri("/bookings/{reservationId}/details", bookingId)).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(responseSpec.bodyToMono(BookingDetailsResponse.class)).thenReturn(bookingMono);
      when(bookingMono.block()).thenReturn(bookingResponse);
      assertThrows(ReviewCreationException.class, () -> reviewService.createReview(request, user));
   }

   @Test
   void testCreateReviewWithIncompleteBooking() {
      Long bookingId = 1L;
      Long customerId = 100L;
      Long outletId = 300L;
      Long companyId = 400L;
      String feedback = "Great service!";
      Integer rating = 5;
      CreateReviewRequest request = new CreateReviewRequest(bookingId, null, rating, feedback);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, customerId, companyId, "user@example.com", authorities);
      BookingDetailsResponse bookingResponse = BookingDetailsResponse.builder()
              .customerId(customerId)
              .carId(200L)
              .outletId(300L)
              .companyId(400L)
              .customerName("John Doe")
              .carModel("Toyota Camry")
              .profilePictureUrl("https://example.com/profile.jpg")
              .bookingStatus("PENDING")
              .build();
      when(webClient.get()).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.uri("/bookings/{reservationId}/details", bookingId)).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(responseSpec.bodyToMono(BookingDetailsResponse.class)).thenReturn(bookingMono);
      when(bookingMono.block()).thenReturn(bookingResponse);
      assertThrows(ReviewCreationException.class, () -> reviewService.createReview(request, user));
   }

   @Test
   void testCreateReviewWithRepositoryException() {
      Long bookingId = 1L;
      Long customerId = 100L;
      Long outletId = 300L;
      Long companyId = 400L;
      String feedback = "Great service!";
      Integer rating = 5;
      CreateReviewRequest request = new CreateReviewRequest(bookingId, null, rating, feedback);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, customerId, companyId, "user@example.com", authorities);
      BookingDetailsResponse bookingResponse = testBookingDetails();
      when(webClient.get()).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.uri("/bookings/{reservationId}/details", bookingId)).thenReturn(requestHeadersUriSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
      when(responseSpec.bodyToMono(BookingDetailsResponse.class)).thenReturn(bookingMono);
      when(bookingMono.block()).thenReturn(bookingResponse);
      when(reviewRepository.save(any(Review.class))).thenThrow(new RuntimeException("Database error"));
      assertThrows(ReviewCreationException.class, () -> reviewService.createReview(request, user));
   }

   @Test
   void testReplyToReviewSuccess() {
      Long reviewId = 1L;
      Long companyId = 400L;
      Long outletId = 300L;
      String replyText = "Thank you for your feedback!";
      ReviewReply reply = new ReviewReply(replyText);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, 100L, companyId, "user@example.com", authorities);
      Review existingReview = new Review();
      existingReview.setCompanyId(companyId);
      existingReview.setOutletId(outletId);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      when(reviewRepository.save(any(Review.class))).thenReturn(existingReview);
      GenericMessageResponse result = reviewService.replyToReview(reviewId, reply, user);
      assertThat(result, is(notNullValue()));
      verify(reviewRepository, atLeast(1)).save(any(Review.class));
   }

   @Test
   void testReplyToReviewUnauthorizedCompany() {
      Long reviewId = 1L;
      Long companyId = 400L;
      Long differentCompanyId = 500L;
      Long outletId = 300L;
      String replyText = "Thank you for your feedback!";
      ReviewReply reply = new ReviewReply(replyText);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, 100L, companyId, "user@example.com", authorities);
      Review existingReview = new Review();
      existingReview.setCompanyId(differentCompanyId);
      existingReview.setOutletId(outletId);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      assertThrows(UnauthorizedException.class, () -> reviewService.replyToReview(reviewId, reply, user));
   }

   @Test
   void testReplyToReviewUnauthorizedOutlet() {
      Long reviewId = 1L;
      Long companyId = 400L;
      Long outletId = 300L;
      Long differentOutletId = 350L;
      String replyText = "Thank you for your feedback!";
      ReviewReply reply = new ReviewReply(replyText);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, 100L, companyId, "user@example.com", authorities);
      Review existingReview = new Review();
      existingReview.setCompanyId(companyId);
      existingReview.setOutletId(differentOutletId);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      assertThrows(UnauthorizedException.class, () -> reviewService.replyToReview(reviewId, reply, user));
   }

   @Test
   void testReplyToReviewNotFound() {
      Long reviewId = 1L;
      Long companyId = 400L;
      Long outletId = 300L;
      String replyText = "Thank you for your feedback!";
      ReviewReply reply = new ReviewReply(replyText);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(outletId, 100L, companyId, "user@example.com", authorities);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());
      assertThrows(NotFoundException.class, () -> reviewService.replyToReview(reviewId, reply, user));
   }

   @Test
   void testUpdateReviewSuccess() {
      Long reviewId = 1L;
      Long customerId = 100L;
      UpdateReviewRequest request = new UpdateReviewRequest("Updated feedback", 4, null);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(300L, customerId, 400L, "user@example.com", authorities);
      Review existingReview = new Review();
      existingReview.setCustomerId(customerId);
      existingReview.setCreatedAt(LocalDateTime.now().minusDays(2));
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      doNothing().when(reviewMapper).updateReviewFromRequest(request, existingReview);
      when(reviewRepository.save(any(Review.class))).thenReturn(existingReview);
      ReviewResponse result = reviewService.updateReview(reviewId, request, user);
      assertThat(result, is(notNullValue()));
      verify(reviewRepository, atLeast(1)).save(any(Review.class));
   }

   @Test
   void testUpdateReviewUnauthorized() {
      Long reviewId = 1L;
      Long customerId = 100L;
      Long differentCustomerId = 200L;
      UpdateReviewRequest request = new UpdateReviewRequest("Updated feedback", 4, null);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(300L, customerId, 400L, "user@example.com", authorities);
      Review existingReview = new Review();
      existingReview.setCustomerId(differentCustomerId);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      assertThrows(UnauthorizedException.class, () -> reviewService.updateReview(reviewId, request, user));
   }

   @Test
   void testUpdateReviewTimeElapsed() {
      Long reviewId = 1L;
      Long customerId = 100L;
      UpdateReviewRequest request = new UpdateReviewRequest("Updated feedback", 4, null);
      Collection<SimpleGrantedAuthority> authorities = List.of();
      SecurityUser user = new SecurityUser(300L, customerId, 400L, "user@example.com", authorities);
      Review existingReview = Review.builder().customerId(customerId).createdAt(LocalDateTime.now().minusDays(10)).build();
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      assertThrows(UnauthorizedException.class, () -> reviewService.updateReview(reviewId, request, user));
   }

   @Test
   void testUpdateReviewNotFound() {
      Long reviewId = 1L;
      Long customerId = 100L;
      UpdateReviewRequest request = new UpdateReviewRequest("Updated feedback", 4, null);
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(300L, customerId, 400L, "user@example.com", authorities);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());
      assertThrows(NotFoundException.class, () -> reviewService.updateReview(reviewId, request, user));
   }

   @Test
   void testGetCompanyReviewAndRating() {
      Long companyId = 400L;
      Double averageRating = 4.5;
      Integer reviewCount = 10;
      when(reviewRepository.findAverageRatingByCompanyId(companyId)).thenReturn(averageRating);
      when(reviewRepository.countByCompanyId(companyId)).thenReturn(reviewCount);
      RatingResponse result = reviewService.getCompanyReviewAndRating(companyId);
      assertThat(result, is(notNullValue()));
      assertEquals(averageRating, result.averageRating());
      assertEquals(reviewCount, result.reviewCount());
      verify(reviewRepository, atLeast(1)).findAverageRatingByCompanyId(companyId);
      verify(reviewRepository, atLeast(1)).countByCompanyId(companyId);
   }

   @Test
   void testGetOutletReviewAndRating() {
      Long outletId = 300L;
      Double averageRating = 3.8;
      Integer reviewCount = 5;
      when(reviewRepository.findAverageRatingByOutletId(outletId)).thenReturn(averageRating);
      when(reviewRepository.countByOutletId(outletId)).thenReturn(reviewCount);
      RatingResponse result = reviewService.getOutletReviewAndRating(outletId);
      assertThat(result, is(notNullValue()));
      assertEquals(averageRating, result.averageRating());
      assertEquals(reviewCount, result.reviewCount());
      verify(reviewRepository, atLeast(1)).findAverageRatingByOutletId(outletId);
      verify(reviewRepository, atLeast(1)).countByOutletId(outletId);
   }

   @Test
   void testGetVehicleReviewCountAndRating() {
      Long carId = 200L;
      Double averageRating = 4.2;
      Integer reviewCount = 8;
      when(reviewRepository.countByCarId(carId)).thenReturn(reviewCount);
      when(reviewRepository.findAverageRatingByCarId(carId)).thenReturn(averageRating);
      RatingResponse result = reviewService.getVehicleReviewCountAndRating(carId);
      assertThat(result, is(notNullValue()));
      assertEquals(averageRating, result.averageRating());
      assertEquals(reviewCount, result.reviewCount());
      verify(reviewRepository, atLeast(1)).countByCarId(carId);
      verify(reviewRepository, atLeast(1)).findAverageRatingByCarId(carId);
   }

   @Test
   void testDeleteReviewSuccess() {
      Long reviewId = 1L;
      Long customerId = 100L;
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(300L, customerId, 400L, "user@example.com", authorities);
      Review existingReview = new Review();
      existingReview.setCustomerId(customerId);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      doNothing().when(reviewRepository).delete(any(Review.class));
      GenericMessageResponse result = reviewService.deleteReview(reviewId, user);
      assertThat(result, is(notNullValue()));
      verify(reviewRepository, atLeast(1)).delete(any(Review.class));
   }

   @Test
   void testDeleteReviewUnauthorized() {
      Long reviewId = 1L;
      Long customerId = 100L;
      Long differentCustomerId = 200L;
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(300L, customerId, 400L, "user@example.com", authorities);
      Review existingReview = new Review();
      existingReview.setCustomerId(differentCustomerId);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(existingReview));
      assertThrows(UnauthorizedException.class, () -> reviewService.deleteReview(reviewId, user));
   }

   @Test
   void testDeleteReviewNotFound() {
      Long reviewId = 1L;
      Long customerId = 100L;
      Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
      SecurityUser user = new SecurityUser(300L, customerId, 400L, "user@example.com", authorities);
      when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());
      assertThrows(NotFoundException.class, () -> reviewService.deleteReview(reviewId, user));
   }

   private BookingDetailsResponse testBookingDetails(){
        return BookingDetailsResponse.builder().customerId(100L).carId(200L).outletId(300L).companyId(400L)
                .customerName("John Doe").carModel("Toyota Camry").profilePictureUrl("https://example.com/profile.jpg").bookingStatus("COMPLETED").build();
    }
}
