package com.bulletinboard.modules.rating.service;

import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.BulletinService;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.rating.constants.RatingConstants;
import com.bulletinboard.modules.rating.dto.CreateReviewRequest;
import com.bulletinboard.modules.rating.dto.ReviewDto;
import com.bulletinboard.modules.rating.entity.Review;
import com.bulletinboard.modules.rating.mapper.ReviewMapper;
import com.bulletinboard.modules.rating.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserService userService;
    private final BulletinService bulletinService;
    private final ReviewMapper reviewMapper;

    @Transactional
    public ReviewDto createReview(Long buyerId, CreateReviewRequest request) {
        User buyer = userService.findById(buyerId);
        User seller = userService.findById(request.getSellerId());

        if (buyerId.equals(seller.getId())) {
            throw new IllegalArgumentException("Cannot review yourself");
        }

        if (request.getBulletinId() != null) {
            boolean alreadyReviewed = reviewRepository.existsBySellerAndBuyerAndBulletinId(
                    seller, buyer, request.getBulletinId());
            if (alreadyReviewed) {
                throw new IllegalArgumentException("You have already reviewed this seller for this bulletin");
            }
        }

        Review review = reviewMapper.toEntity(request);
        review.setBuyer(buyer);
        review.setSeller(seller);

        if (request.getBulletinId() != null) {
            Bulletin bulletin = bulletinService.findById(request.getBulletinId());
            review.setBulletin(bulletin);
        }

        Review savedReview = reviewRepository.save(review);
        log.info("Review created: {} reviewed {} - status: PENDING",
                buyer.getEmail(), seller.getEmail());

        return reviewMapper.toDto(savedReview);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDto> getSellerReviews(Long sellerId, Pageable pageable) {
        User seller = userService.findById(sellerId);
        Page<Review> reviews = reviewRepository.findBySellerOrderByCreatedAtDesc(seller, pageable);
        return reviews.map(reviewMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDto> getPendingReviews(Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByStatusOrderByCreatedAtAsc(
                RatingConstants.REVIEW_STATUS_PENDING, pageable);
        return reviews.map(reviewMapper::toDto);
    }

    @Transactional
    public ReviewDto moderateReview(Long reviewId, Long moderatorId, String status, String reason) {
        User moderator = userService.findById(moderatorId);

        if (!moderator.getRole().equals(User.Role.ADMIN)) {
            throw new SecurityException("Only admin can moderate reviews");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        int updated = reviewRepository.moderateReview(reviewId, status, moderator, reason);

        if (updated == 0) {
            throw new RuntimeException("Failed to moderate review");
        }

        log.info("Review {} moderated by {}: status = {}", reviewId, moderator.getEmail(), status);

        return reviewMapper.toDto(reviewRepository.findById(reviewId).orElseThrow());
    }

    @Transactional(readOnly = true)
    public double getSellerRatingFromReviews(Long sellerId) {
        User seller = userService.findById(sellerId);
        Double avg = reviewRepository.getAverageRatingFromReviews(seller);
        return avg != null ? avg : 0.0;
    }
}