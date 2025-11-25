package com.crs.reviewservice.controller;

import com.crs.reviewservice.dto.*;
import com.crs.reviewservice.entity.Review;
import com.crs.reviewservice.security.SecurityUser;
import com.crs.reviewservice.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class ReviewControllerTest {

    @Mock
    private ReviewService reviewService;

    private ReviewController reviewController;

    @Mock
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        reviewController = new ReviewController(reviewService);
    }

    @Test
    void testSubmitReviewWithValidRequest() {
        CreateReviewRequest request = new CreateReviewRequest(123L, List.of("photo1.jpg", "photo2.jpg"), 5, "Excellent service!");
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser user = new SecurityUser(1L, 2L, 3L, "test@example.com", authorities);
        ReviewResponse expectedReview = testReview();
        doReturn(expectedReview).when(reviewService).createReview(request, user);
        ReviewResponse result = reviewController.submitReview(request, user);
        assertThat(result, is(sameInstance(expectedReview)));
        verify(reviewService, atLeast(1)).createReview(request, user);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testSubmitReviewWithMinimalRequest() {
        CreateReviewRequest request = new CreateReviewRequest(456L, new ArrayList<>(), 1, null);
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser user = new SecurityUser(5L, 6L, 7L, "customer@test.com", authorities);
        ReviewResponse expectedReview = testReview();
        doReturn(expectedReview).when(reviewService).createReview(request, user);
        ReviewResponse result = reviewController.submitReview(request, user);
        assertNotNull(result);
        assertThat(result, is(sameInstance(expectedReview)));
        verify(reviewService, atLeast(1)).createReview(request, user);
    }

    @Test
    void testReplyToReviewWithBusinessAdmin() {
        Long reviewId = 100L;
        ReviewReply reply = new ReviewReply("Thank you for your feedback!");
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_BUSINESS_ADMIN"));
        SecurityUser user = new SecurityUser(8L, 9L, 10L, "admin@business.com", authorities);
        GenericMessageResponse expectedResponse = GenericMessageResponse.builder().message("Reply added successfully").build();
        doReturn(expectedResponse).when(reviewService).replyToReview(reviewId, reply, user);
        GenericMessageResponse result = reviewController.replyToReview(reviewId, reply, user);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(reviewService, atLeast(1)).replyToReview(reviewId, reply, user);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testReplyToReviewWithCustomerServiceRep() {
        Long reviewId = 200L;
        ReviewReply reply = new ReviewReply("We appreciate your review!");
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER_SERVICE_REP"));
        SecurityUser user = new SecurityUser(11L, 12L, 13L, "service@company.com", authorities);
        GenericMessageResponse expectedResponse = GenericMessageResponse.builder().message("Reply submitted successfully").build();
        doReturn(expectedResponse).when(reviewService).replyToReview(reviewId, reply, user);
        GenericMessageResponse result = reviewController.replyToReview(reviewId, reply, user);
        assertEquals(expectedResponse, result);
        verify(reviewService, atLeast(1)).replyToReview(reviewId, reply, user);
    }

    @Test
    void testUpdateReviewWithValidRequest() {
        Long reviewId = 300L;
        List<MultipartFile> images = List.of(mock(MultipartFile.class), mock(MultipartFile.class));
        UpdateReviewRequest request = new UpdateReviewRequest("Updated feedback", 4, images);
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser user = new SecurityUser(14L, 15L, 16L, "customer@update.com", authorities);
        ReviewResponse expectedReview = testReview();
        doReturn(expectedReview).when(reviewService).updateReview(reviewId, request, user);
        ReviewResponse result = reviewController.updateReview(reviewId, request, user);
        assertThat(result, is(notNullValue()));
        assertThat(result, is(sameInstance(expectedReview)));
        verify(reviewService, atLeast(1)).updateReview(reviewId, request, user);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testUpdateReviewWithNullImages() {
        Long reviewId = 400L;
        UpdateReviewRequest request = new UpdateReviewRequest("Simple update", 3, null);
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser user = new SecurityUser(17L, 18L, 19L, "simple@customer.com", authorities);
        ReviewResponse expectedReview = testReview();
        doReturn(expectedReview).when(reviewService).updateReview(reviewId, request, user);
        ReviewResponse result = reviewController.updateReview(reviewId, request, user);
        assertNotNull(result);
        verify(reviewService, atLeast(1)).updateReview(reviewId, request, user);
    }

    @Test
    void testDeleteReviewSuccessfully() {
        Long reviewId = 500L;
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser user = new SecurityUser(20L, 21L, 22L, "delete@customer.com", authorities);
        GenericMessageResponse expectedResponse = GenericMessageResponse.builder().message("Review deleted successfully").build();
        doReturn(expectedResponse).when(reviewService).deleteReview(reviewId, user);
        GenericMessageResponse result = reviewController.deleteReview(reviewId, user);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(reviewService, atLeast(1)).deleteReview(reviewId, user);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testGetCompanyReviewsWithMultipleReviews() {
        Long companyId = 600L;
        Page<ReviewResponse> expectedReviews = new PageImpl<>(List.of(
                ReviewResponse.builder().feedback("Good").rating(4.0).build(),
                ReviewResponse.builder().feedback("Average").rating(3.0).build(),
                ReviewResponse.builder().feedback("Bad").rating(2.0).build()));
        doReturn(expectedReviews).when(reviewService).getCompanyReviews(companyId,pageable );
        Page<ReviewResponse> result = reviewController.getCompanyReviews(companyId, pageable);
        assertThat(result, is(sameInstance(expectedReviews)));
        assertEquals(3, result.getTotalElements());
        verify(reviewService, atLeast(1)).getCompanyReviews(companyId, pageable);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testGetCompanyReviewsWithEmptyList() {
        Long companyId = 700L;
        Page<Review> expectedReviews = new PageImpl<>(List.of(), pageable, 0L);
        doReturn(expectedReviews).when(reviewService).getCompanyReviews(companyId, pageable);
        Page<ReviewResponse> result = reviewController.getCompanyReviews(companyId, pageable);
        assertThat(result, is(sameInstance(expectedReviews)));
        assertEquals(0, result.getTotalElements());
        verify(reviewService, atLeast(1)).getCompanyReviews(companyId, pageable);
    }

    @Test
    void testGetCompanyReviewCountAndRatingWithHighRating() {
        Long companyId = 800L;
        RatingResponse expectedResponse = new RatingResponse(4.5, 100);
        doReturn(expectedResponse).when(reviewService).getCompanyReviewAndRating(companyId);
        RatingResponse result = reviewController.getCompanyReviewCountAndRating(companyId);
        assertThat(result, is(sameInstance(expectedResponse)));
        assertEquals(4.5, result.averageRating());
        assertEquals(100, result.reviewCount());
        verify(reviewService, atLeast(1)).getCompanyReviewAndRating(companyId);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testGetCompanyReviewCountAndRatingWithZeroReviews() {
        Long companyId = 900L;
        RatingResponse expectedResponse = new RatingResponse(0.0, 0);
        doReturn(expectedResponse).when(reviewService).getCompanyReviewAndRating(companyId);
        RatingResponse result = reviewController.getCompanyReviewCountAndRating(companyId);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(reviewService, atLeast(1)).getCompanyReviewAndRating(companyId);
    }

    @Test
    void testGetOutletReviewsWithSingleReview() {
        Long outletId = 1000L;
        Page<ReviewResponse> expectedReviews = testReviews();
        doReturn(expectedReviews).when(reviewService).getOutletReviews(outletId, pageable);
        Page<ReviewResponse> result = reviewController.getOutletReviews(outletId, pageable);
        assertThat(result, is(sameInstance(expectedReviews)));
        assertEquals(3, result.getTotalElements());
        verify(reviewService, atLeast(1)).getOutletReviews(outletId,pageable);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testGetOutletReviewsWithMultipleReviews() {
        Long outletId = 1100L;
        Page<ReviewResponse> expectedReviews = testReviews();

        doReturn(expectedReviews).when(reviewService).getOutletReviews(outletId, pageable);
        Page<ReviewResponse> result = reviewController.getOutletReviews(outletId, pageable);
        assertNotNull(result);
        assertThat(result, is(sameInstance(expectedReviews)));
        verify(reviewService, atLeast(1)).getOutletReviews(outletId, pageable);
    }

    @Test
    void testGetOutletReviewCountAndRatingWithAverageRating() {
        Long outletId = 1200L;
        RatingResponse expectedResponse = new RatingResponse(3.8, 25);
        doReturn(expectedResponse).when(reviewService).getOutletReviewAndRating(outletId);
        RatingResponse result = reviewController.getOutletReviewCountAndRating(outletId);
        assertThat(result, is(sameInstance(expectedResponse)));
        assertEquals(3.8, result.averageRating());
        assertEquals(25, result.reviewCount());
        verify(reviewService, atLeast(1)).getOutletReviewAndRating(outletId);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testGetOutletReviewCountAndRatingWithNullRating() {
        Long outletId = 1300L;
        RatingResponse expectedResponse = new RatingResponse(null, 0);
        doReturn(expectedResponse).when(reviewService).getOutletReviewAndRating(outletId);
        RatingResponse result = reviewController.getOutletReviewCountAndRating(outletId);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(reviewService, atLeast(1)).getOutletReviewAndRating(outletId);
    }

    @Test
    void testGetVehicleReviewsWithHighRatingReviews() {
        Long carId = 1400L;
        Page<ReviewResponse> expectedReviews = testReviews();
        doReturn(expectedReviews).when(reviewService).getVehicleReviews(carId, pageable);
        Page<ReviewResponse> result = reviewController.getVehicleReviews(carId, pageable);
        assertThat(result, is(sameInstance(expectedReviews)));
        assertEquals(3, result.getTotalElements());
        verify(reviewService, atLeast(1)).getVehicleReviews(carId, pageable);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testGetVehicleReviewsWithEmptyResult() {
        Long carId = 1500L;
        Page<ReviewResponse> expectedReviews = emptyReviews();
        doReturn(expectedReviews).when(reviewService).getVehicleReviews(carId, pageable);
        Page<ReviewResponse> result = reviewController.getVehicleReviews(carId, pageable);
        assertThat(result, is(sameInstance(expectedReviews)));
        assertEquals(0, result.getTotalElements());
        verify(reviewService, atLeast(1)).getVehicleReviews(carId, pageable);
    }

    @Test
    void testGetVehicleReviewCountAndRatingWithPerfectRating() {
        Long carId = 1600L;
        RatingResponse expectedResponse = new RatingResponse(5.0, 50);
        doReturn(expectedResponse).when(reviewService).getVehicleReviewCountAndRating(carId);
        RatingResponse result = reviewController.getVehicleReviewCountAndRating(carId);
        assertThat(result, is(sameInstance(expectedResponse)));
        assertEquals(5.0, result.averageRating());
        assertEquals(50, result.reviewCount());
        verify(reviewService, atLeast(1)).getVehicleReviewCountAndRating(carId);
        verifyNoMoreInteractions(reviewService);
    }

    @Test
    void testGetVehicleReviewCountAndRatingWithLowRating() {
        Long carId = 1700L;
        RatingResponse expectedResponse = new RatingResponse(2.1, 10);
        doReturn(expectedResponse).when(reviewService).getVehicleReviewCountAndRating(carId);
        RatingResponse result = reviewController.getVehicleReviewCountAndRating(carId);
        assertNotNull(result);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(reviewService, atLeast(1)).getVehicleReviewCountAndRating(carId);
    }

    @Test
    void testControllerConstructorInitialization() {
        ReviewService mockService = mock(ReviewService.class);
        ReviewController controller = new ReviewController(mockService);
        assertNotNull(controller);
    }

    @Test
    void testReplyToReviewWithEmptyReply() {
        Long reviewId = 1800L;
        ReviewReply reply = new ReviewReply("");
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_BUSINESS_ADMIN"));
        SecurityUser user = new SecurityUser(25L, 26L, 27L, "empty@reply.com", authorities);
        GenericMessageResponse expectedResponse = GenericMessageResponse.builder().message("Empty reply processed").build();
        doReturn(expectedResponse).when(reviewService).replyToReview(reviewId, reply, user);
        GenericMessageResponse result = reviewController.replyToReview(reviewId, reply, user);
        assertThat(result, is(sameInstance(expectedResponse)));
        verify(reviewService, atLeast(1)).replyToReview(reviewId, reply, user);
    }

    @Test
    void testSubmitReviewWithMaxRating() {
        CreateReviewRequest request = new CreateReviewRequest(999L, List.of("max-rating-photo.jpg"), 5, "Perfect experience!");
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser user = new SecurityUser(28L, 29L, 30L, "max@rating.com", authorities);
        ReviewResponse expectedReview = testReview();
        doReturn(expectedReview).when(reviewService).createReview(request, user);
        ReviewResponse result = reviewController.submitReview(request, user);
        assertThat(result, is(sameInstance(expectedReview)));
        verify(reviewService, atLeast(1)).createReview(request, user);
    }

    @Test
    void testUpdateReviewWithEmptyImages() {
        Long reviewId = 2000L;
        UpdateReviewRequest request = new UpdateReviewRequest("Updated with empty images", 2, new ArrayList<>());
        Collection<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
        SecurityUser user = new SecurityUser(31L, 32L, 33L, "empty@images.com", authorities);
        ReviewResponse expectedReview = testReview();
        doReturn(expectedReview).when(reviewService).updateReview(reviewId, request, user);
        ReviewResponse result = reviewController.updateReview(reviewId, request, user);
        assertNotNull(result);
        assertThat(result, is(sameInstance(expectedReview)));
        verify(reviewService, atLeast(1)).updateReview(reviewId, request, user);
    }

    private  ReviewResponse testReview(){
        return ReviewResponse.builder().feedback("This is a test review").rating(2.0).likes(3).build();
    }

    private Page<ReviewResponse> testReviews(){
        return new PageImpl<>(List.of(ReviewResponse.builder().feedback("Good").rating(4.0).build(),
                ReviewResponse.builder().feedback("Average").rating(3.0).build(),
                ReviewResponse.builder().feedback("Bad").rating(2.0).build()));
    }

    private Page<ReviewResponse> emptyReviews(){
        return new PageImpl<>(List.of());
    }
}
