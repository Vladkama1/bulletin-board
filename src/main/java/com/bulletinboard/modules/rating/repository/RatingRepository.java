package com.bulletinboard.modules.rating.repository;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.modules.rating.entity.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    Page<Rating> findBySellerOrderByCreatedAtDesc(User seller, Pageable pageable);

    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.seller = :seller AND r.type = 'SELLER'")
    Double getAverageRatingForSeller(@Param("seller") User seller);

    @Query("SELECT COUNT(r) FROM Rating r WHERE r.seller = :seller AND r.score >= 4")
    long countPositiveRatings(@Param("seller") User seller);

    @Query("SELECT COUNT(r) FROM Rating r WHERE r.seller = :seller")
    long countTotalRatings(@Param("seller") User seller);

    boolean existsBySellerAndRaterAndBulletinId(User seller, User rater, Long bulletinId);
}