package com.crs.reviewservice.controller;

import com.crs.reviewservice.dto.*;
import com.crs.reviewservice.security.SecurityUser;
import com.crs.reviewservice.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


/**
 * Controller for handling review-related requests
 * @author Edem
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/reviews/submit")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Submit a review for a company, outlet, or vehicle")
    public ReviewResponse submitReview(@RequestBody CreateReviewRequest request,
                               @AuthenticationPrincipal SecurityUser user) {
        return reviewService.createReview(request, user);
    }

    @PatchMapping("/{reviewId}/reply")
    @PreAuthorize("hasAnyRole('BUSINESS_ADMIN', 'CUSTOMER_SERVICE_REP')")
    @Operation(summary = "Reply to a review")
    public GenericMessageResponse replyToReview(@PathVariable Long reviewId,
                                                @RequestBody ReviewReply reply,
                                                @AuthenticationPrincipal SecurityUser user) {
        return reviewService.replyToReview(reviewId, reply, user);
    }

    @PatchMapping("/{reviewId}/edit")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Update an existing review")
    public ReviewResponse updateReview(@PathVariable("reviewId") Long reviewId,
                               @RequestBody UpdateReviewRequest request,
                               @AuthenticationPrincipal SecurityUser user) {
        return reviewService.updateReview(reviewId, request, user);
    }

    @DeleteMapping("/{reviewId}/delete")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Delete a review")
    public GenericMessageResponse deleteReview(@PathVariable Long reviewId,
                                               @AuthenticationPrincipal SecurityUser user) {
        return reviewService.deleteReview(reviewId, user);
    }

    @GetMapping("/companies/{companyId}/reviews")
    @Operation(summary = "Get all reviews for a company")
    public Page<ReviewResponse> getCompanyReviews(@PathVariable Long companyId, Pageable pageable) {
        return reviewService.getCompanyReviews(companyId, pageable);
    }

    @GetMapping("/companies/{companyId}/ratings")
    @Operation(summary = "Get review count and average rating for a company")
    public RatingResponse getCompanyReviewCountAndRating(@PathVariable Long companyId) {
        return reviewService.getCompanyReviewAndRating(companyId);
    }

    @GetMapping("/outlets/{outletId}/reviews")
    @Operation(summary = "Get all reviews for an outlet")
    public Page<ReviewResponse> getOutletReviews(@PathVariable Long outletId, Pageable pageable) {
        return reviewService.getOutletReviews(outletId, pageable);
    }

    @GetMapping("/outlets/{outletId}/ratings")
    @Operation(summary = "Get review count and average ratings for an outlet")
    public RatingResponse getOutletReviewCountAndRating(@PathVariable Long outletId) {
        return reviewService.getOutletReviewAndRating(outletId);
    }

    @GetMapping("/cars/{carId}/reviews")
    @Operation(summary = "Get all reviews for a vehicle")
    public Page<ReviewResponse> getVehicleReviews(@PathVariable Long carId, Pageable pageable) {
        return reviewService.getVehicleReviews(carId, pageable);
    }

    @GetMapping("/cars/{carId}/ratings")
    @Operation(summary = "Get review count and average ratings for a vehicle")
    public RatingResponse getVehicleReviewCountAndRating(@PathVariable("carId") Long carId) {
        return reviewService.getVehicleReviewCountAndRating(carId);
    }

    @GetMapping("/like/{reviewId}")
    @Operation(summary = "Like a review")
    public GenericMessageResponse likeReview(@PathVariable Long reviewId,
                                             @AuthenticationPrincipal SecurityUser user) {
        return reviewService.likeReview(reviewId, user);
    }

}