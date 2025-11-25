package com.crs.reviewservice.service;

import com.crs.reviewservice.dto.*;
import com.crs.reviewservice.security.SecurityUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for managing reviews in the review service.
 * This interface defines methods for creating, updating, retrieving, and deleting reviews,
 * as well as handling replies to reviews and fetching review statistics.
 * @author Edem
 */
public interface ReviewService {
    /**
     * Creates a new review based on the provided request and user information.
     *
     * @param request the details of the review to be created
     * @param user    the user creating the review
     * @return the created Review object
     */
    ReviewResponse createReview(CreateReviewRequest request, SecurityUser user);

    /**
     * Replies to an existing review with the provided reply details.
     *
     * @param reviewId the ID of the review to which the reply is being made
     * @param reply    the reply details to be added to the review
     * @param user     the user replying to the review
     * @return a GenericMessageResponse indicating the result of the operation
     */
    GenericMessageResponse replyToReview (Long reviewId, ReviewReply reply, SecurityUser user);

    /**
     * Updates an existing review based on the provided request and user information.
     *
     * @param request the details of the review to be updated
     * @param user    the user updating the review
     * @return a Mono containing the updated Review object
     */
    ReviewResponse updateReview(Long id, UpdateReviewRequest request, SecurityUser user);

    /**
     * Retrieves all reviews for a specific company.
     *
     * @param companyId the ID of the company for which reviews are to be retrieved
     * @return a list of reviews associated with the specified company
     */
    Page<ReviewResponse> getCompanyReviews(Long companyId, Pageable pageable);

    /**
     * Retrieves all reviews for a specific outlet.
     *
     * @param outletId the ID of the outlet for which reviews are to be retrieved
     * @return a list of reviews associated with the specified outlet
     */
    Page<ReviewResponse> getOutletReviews(Long outletId, Pageable pageable);

    /**
     * Retrieves all reviews for a specific vehicle.
     *
     * @param carId the ID of the vehicle for which reviews are to be retrieved
     * @return a list of reviews associated with the specified vehicle
     */
    Page<ReviewResponse> getVehicleReviews(Long carId, Pageable pageable);

    /**
     * Retrieves the review count and average rating for a specific company.
     *
     * @param companyId the ID of the company for which the review count and rating are to be retrieved
     * @return a RatingResponse containing the review count and average rating for the specified company
     */
    RatingResponse getCompanyReviewAndRating(Long companyId);

    /**
     * Retrieves the review count and average rating for a specific outlet.
     *
     * @param outletId the ID of the outlet for which the review count and rating are to be retrieved
     * @return a RatingResponse containing the review count and average rating for the specified outlet
     */
    RatingResponse getOutletReviewAndRating(Long outletId);

    /**
     * Retrieves the review count and average rating for a specific vehicle.
     *
     * @param carId the ID of the vehicle for which the review count and rating are to be retrieved
     * @return a RatingResponse containing the review count and average rating for the specified vehicle
     */
    RatingResponse getVehicleReviewCountAndRating(Long carId);

    /**
     * Deletes a review based on the provided review ID and user information.
     *
     * @param reviewId the ID of the review to be deleted
     * @param user     the user requesting the deletion
     * @return a GenericMessageResponse indicating the result of the deletion operation
     */
    GenericMessageResponse deleteReview(Long reviewId, SecurityUser user);

    /**
     * Likes a review based on the provided review ID and user information.
     *
     * @param reviewId the ID of the review to be liked
     * @param securityUser     the user liking the review
     * @return a GenericMessageResponse indicating the result of the like operation
     */
    GenericMessageResponse likeReview(Long reviewId, SecurityUser securityUser);
}
