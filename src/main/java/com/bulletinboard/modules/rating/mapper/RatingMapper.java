package com.bulletinboard.modules.rating.mapper;

import com.bulletinboard.modules.rating.dto.CreateRatingRequest;
import com.bulletinboard.modules.rating.dto.RatingDto;
import com.bulletinboard.modules.rating.entity.Rating;
import org.springframework.stereotype.Component;

@Component
public class RatingMapper {

    public RatingDto toDto(Rating rating) {
        if (rating == null) {
            return null;
        }

        return RatingDto.builder()
                .id(rating.getId())
                .sellerId(rating.getSeller().getId())
                .sellerName(rating.getSeller().getName())
                .raterId(rating.getRater().getId())
                .raterName(rating.getRater().getName())
                .bulletinId(rating.getBulletin() != null ? rating.getBulletin().getId() : null)
                .bulletinTitle(rating.getBulletin() != null ? rating.getBulletin().getTitle() : null)
                .score(rating.getScore())
                .type(rating.getType())
                .comment(rating.getComment())
                .verified(rating.isVerified())
                .createdAt(rating.getCreatedAt())
                .build();
    }

    public Rating toEntity(CreateRatingRequest request) {
        if (request == null) {
            return null;
        }

        Rating rating = new Rating();
        rating.setScore(request.getScore());
        rating.setType(request.getType());
        rating.setComment(request.getComment());

        return rating;
    }
}