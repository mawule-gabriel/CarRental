package com.crs.reviewservice.repository;

import com.crs.reviewservice.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



public interface ReviewRepository extends JpaRepository<Review, Long> {
    /**
     * Finds all reviews associated with a specific company ID.
     * @param companyId the ID of the company
     * @return a List of Review objects
     */
    Page<Review> findByCompanyId(Long companyId, Pageable pageable);

    /**
     * Finds all reviews associated with a specific car ID.
     * @param carId the ID of the car
     * @return a List of Review objects
     */
    Page<Review> findByCarId(Long carId, Pageable pageable);

    /**
     * Finds all reviews associated with a specific outlet ID.
     * @param outletId the ID of the outlet
     * @return a List of Review objects
     */
    Page<Review> findByOutletId(Long outletId, Pageable pageable);

    /**
     * Find the average rating for a specific company ID.
     * @param companyId the ID of the company
     * @return a Double representing the average rating
     */
    @Query("SELECT ROUND(AVG(r.rating), 1) FROM Review r WHERE r.companyId = :companyId")
    Double findAverageRatingByCompanyId(@Param("companyId") Long companyId);

    /**
     * Find the average rating for a specific car ID.
     * @param carId the ID of the car
     * @return a Double representing the average rating
     */
    @Query("SELECT ROUND(AVG(r.rating), 1) FROM Review r WHERE r.carId = :carId")
    Double findAverageRatingByCarId(@Param("carId") Long carId);

    /**
     * Find the average rating for a specific outlet ID.
     * @param outletId the ID of the outlet
     * @return a Double representing the average rating
     */
    @Query("SELECT ROUND(AVG(r.rating), 1) FROM Review r WHERE r.outletId = :outletId")
    Double findAverageRatingByOutletId(@Param("outletId") Long outletId);
    /**
     * Count the number of reviews for a specific company ID.
     * @param companyId the ID of the company
     * @return an Integer representing the count of reviews
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.companyId = :companyId")
    Integer countByCompanyId(@Param("companyId") Long companyId);

    /**
     * Count the number of reviews for a specific car ID.
     * @param carId the ID of the car
     * @return an Integer representing the count of reviews
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.carId = :carId")
    Integer countByCarId(@Param("carId") Long carId);

    /**
     * Count the number of reviews for a specific outlet ID.
     * @param outletId the ID of the outlet
     * @return an Integer representing the count of reviews
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.outletId = :outletId")
    Integer countByOutletId(@Param("outletId") Long outletId);

}
