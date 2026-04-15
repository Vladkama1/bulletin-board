package com.bulletinboard.modules.rating.repository;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.modules.rating.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findBySellerOrderByCreatedAtDesc(User seller, Pageable pageable);

    Page<Review> findByStatusOrderByCreatedAtAsc(String status, Pageable pageable);

    @Modifying
    @Transactional
    @Query("UPDATE Review r SET r.status = :status, r.moderator = :moderator, r.moderatedAt = CURRENT_TIMESTAMP, " +
            "r.rejectionReason = :reason WHERE r.id = :id")
    int moderateReview(@Param("id") Long id, @Param("status") String status,
                       @Param("moderator") User moderator, @Param("reason") String reason);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.seller = :seller AND r.status = 'APPROVED'")
    Double getAverageRatingFromReviews(@Param("seller") User seller);

    boolean existsBySellerAndBuyerAndBulletinId(User seller, User buyer, Long bulletinId);
}