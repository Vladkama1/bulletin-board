package com.bulletinboard.modules.rating.mapper;

import com.bulletinboard.modules.rating.dto.CreateReviewRequest;
import com.bulletinboard.modules.rating.dto.ReviewDto;
import com.bulletinboard.modules.rating.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewDto toDto(Review review) {
        if (review == null) {
            return null;
        }

        return ReviewDto.builder()
                .id(review.getId())
                .sellerId(review.getSeller().getId())
                .sellerName(review.getSeller().getName())
                .buyerId(review.getBuyer().getId())
                .buyerName(review.getBuyer().getName())
                .bulletinId(review.getBulletin() != null ? review.getBulletin().getId() : null)
                .bulletinTitle(review.getBulletin() != null ? review.getBulletin().getTitle() : null)
                .content(review.getContent())
                .rating(review.getRating())
                .status(review.getStatus())
                .rejectionReason(review.getRejectionReason())
                .createdAt(review.getCreatedAt())
                .moderatedAt(review.getModeratedAt())
                .build();
    }

    public Review toEntity(CreateReviewRequest request) {
        if (request == null) {
            return null;
        }

        Review review = new Review();
        review.setContent(request.getContent());
        review.setRating(request.getRating());
        review.setStatus("PENDING");

        return review;
    }
}