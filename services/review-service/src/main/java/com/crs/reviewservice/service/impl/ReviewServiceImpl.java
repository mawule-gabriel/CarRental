package com.crs.reviewservice.service.impl;

import com.crs.reviewservice.dto.*;
import com.crs.reviewservice.entity.Review;
import com.crs.reviewservice.exception.NotFoundException;
import com.crs.reviewservice.exception.ReviewCreationException;
import com.crs.reviewservice.exception.UnauthorizedException;
import com.crs.reviewservice.repository.ReviewMapper;
import com.crs.reviewservice.repository.ReviewRepository;
import com.crs.reviewservice.security.SecurityUser;
import com.crs.reviewservice.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;

import static com.crs.reviewservice.util.CustomMessages.*;


/**
 * Service for handling review-related operations
 * @author Edem
 */
@RequiredArgsConstructor
@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final WebClient webClient;
    private final ReviewMapper reviewMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public ReviewResponse createReview(CreateReviewRequest request, SecurityUser user) {
        BookingDetailsResponse bookingDetails = getBookingDetails(request.bookingId());

        if (bookingDetails == null || !bookingDetails.customerId().equals(user.userId()) || !"COMPLETED".equals(bookingDetails.bookingStatus())) {
            throw new ReviewCreationException(INVALID_OR_INCOMPLETE_BOOKING);
        }

        Review review = Review.builder()
                .reservationId(request.bookingId())
                .carId(bookingDetails.carId())
                .outletId(bookingDetails.outletId())
                .companyId(bookingDetails.companyId())
                .customerId(user.userId())
                .feedback(request.feedback())
                .rating(request.rating())
                .customerName(bookingDetails.customerName())
                .carName(bookingDetails.carModel())
                .profilePictureUrl(bookingDetails.profilePictureUrl())
                .build();

        try {
            reviewRepository.save(review);
            return buildReviewResponse(review);
        } catch (Exception e) {
            throw new ReviewCreationException(REVIEW_CREATION_FAILED, e);
        }
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public GenericMessageResponse replyToReview(Long reviewId, ReviewReply reply, SecurityUser user) {
        Long companyId = user.companyId();
        Long outletId = user.outletId();

        Review review = getReview(reviewId);


        if (!companyId.equals(review.getCompanyId()) || !outletId.equals(review.getOutletId())) {
            throw new UnauthorizedException(UNAUTHORIZED_ACTION);
        }

        review.setReply(reply.replyText());
        reviewRepository.save(review);

        return new GenericMessageResponse(REVIEW_REPLY_SUCCESS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ReviewResponse updateReview(Long id, UpdateReviewRequest request, SecurityUser user) {
        Review review = getReview(id);

        if (!review.getCustomerId().equals(user.userId())) {
            throw new UnauthorizedException(UNAUTHORIZED_ACTION);
        }

        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        if (review.getCreatedAt().isBefore(threeDaysAgo)) {
            throw new UnauthorizedException(UPDATE_TIME_ELAPSED);
        }

        reviewMapper.updateReviewFromRequest(request, review);
        reviewRepository.save(review);
        return buildReviewResponse(review);
    }

    private Review getReview(Long id) {
        return reviewRepository.findById(id).orElseThrow(() -> new NotFoundException(REVIEW_NOT_FOUND));
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public Page<ReviewResponse> getCompanyReviews(Long companyId,Pageable pageable) {
        return reviewRepository.findByCompanyId(companyId, pageable).map(this::buildReviewResponse);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<ReviewResponse> getOutletReviews(Long outletId,Pageable pageable) {
        return reviewRepository.findByOutletId(outletId, pageable).map(this::buildReviewResponse);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<ReviewResponse> getVehicleReviews(Long carId, Pageable pageable) {
        return reviewRepository.findByCarId(carId, pageable).map(this::buildReviewResponse);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public RatingResponse getCompanyReviewAndRating(Long companyId) {

        Double averageRating = reviewRepository.findAverageRatingByCompanyId(companyId);
        Integer reviewCount = reviewRepository.countByCompanyId(companyId);

        return new RatingResponse(averageRating, reviewCount);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public RatingResponse getOutletReviewAndRating(Long outletId) {

        Double averageRating = reviewRepository.findAverageRatingByOutletId(outletId);
        Integer reviewCount = reviewRepository.countByOutletId(outletId);

        return new RatingResponse(averageRating, reviewCount);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public RatingResponse getVehicleReviewCountAndRating(Long carId) {

        Integer reviewCount = reviewRepository.countByCarId(carId);
        Double averageRating = reviewRepository.findAverageRatingByCarId(carId);

        return new RatingResponse(averageRating, reviewCount);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public GenericMessageResponse deleteReview(Long reviewId, SecurityUser user) {
        Review review = getReview(reviewId);

        if (!review.getCustomerId().equals(user.userId())) {
            throw new UnauthorizedException(UNAUTHORIZED_ACTION);
        }

        reviewRepository.delete(review);

        return new GenericMessageResponse(REVIEW_DELETED_SUCCESS);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GenericMessageResponse likeReview(Long reviewId, SecurityUser securityUser) {
        Review review = getReview(reviewId);
        Long userId = securityUser.userId();

        if (!review.getLikedBy().contains(userId)) {
            review.getLikedBy().add(userId);
            review.setLikes(review.getLikes() + 1);
        }
        reviewRepository.save(review);
        return new GenericMessageResponse(REVIEW_LIKED_SUCCESS);
    }

    private BookingDetailsResponse getBookingDetails(Long bookingId) {
        return webClient
                .get().uri("/bookings/{reservationId}/details", bookingId)
                .retrieve().bodyToMono(BookingDetailsResponse.class)
                .block();
    }

    private ReviewResponse buildReviewResponse(Review review) {
        return ReviewResponse.builder()
                .feedback(review.getFeedback())
                .reply(review.getReply())
                .rating((double) review.getRating())
                .likes(review.getLikes())
                .customerName(review.getCustomerName())
                .carName(review.getCarName())
                .profilePictureUrl(review.getProfilePictureUrl())
                .build();
    }
}
