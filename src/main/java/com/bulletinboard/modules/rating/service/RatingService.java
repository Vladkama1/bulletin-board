package com.bulletinboard.modules.rating.service;

import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.BulletinService;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.rating.constants.RatingConstants;
import com.bulletinboard.modules.rating.dto.CreateRatingRequest;
import com.bulletinboard.modules.rating.dto.RatingDto;
import com.bulletinboard.modules.rating.entity.Rating;
import com.bulletinboard.modules.rating.mapper.RatingMapper;
import com.bulletinboard.modules.rating.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserService userService;
    private final BulletinService bulletinService;
    private final RatingMapper ratingMapper;

    @Transactional
    public RatingDto createRating(Long raterId, CreateRatingRequest request) {
        User rater = userService.findById(raterId);
        User seller = userService.findById(request.getSellerId());

        if (raterId.equals(seller.getId())) {
            throw new IllegalArgumentException("Cannot rate yourself");
        }

        if (request.getBulletinId() != null) {
            boolean alreadyRated = ratingRepository.existsBySellerAndRaterAndBulletinId(
                    seller, rater, request.getBulletinId());
            if (alreadyRated) {
                throw new IllegalArgumentException("You have already rated this seller for this bulletin");
            }
        }

        Rating rating = ratingMapper.toEntity(request);
        rating.setRater(rater);
        rating.setSeller(seller);

        if (request.getBulletinId() != null) {
            Bulletin bulletin = bulletinService.findById(request.getBulletinId());
            rating.setBulletin(bulletin);
        }

        Rating savedRating = ratingRepository.save(rating);
        log.info("Rating created: {} rated {} with score {}",
                rater.getEmail(), seller.getEmail(), request.getScore());

        return ratingMapper.toDto(savedRating);
    }

    @Transactional(readOnly = true)
    public Page<RatingDto> getSellerRatings(Long sellerId, Pageable pageable) {
        User seller = userService.findById(sellerId);
        Page<Rating> ratings = ratingRepository.findBySellerOrderByCreatedAtDesc(seller, pageable);
        return ratings.map(ratingMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Double getSellerAverageRating(Long sellerId) {
        User seller = userService.findById(sellerId);
        Double avg = ratingRepository.getAverageRatingForSeller(seller);
        return avg != null ? avg : RatingConstants.DEFAULT_RATING;
    }

    @Transactional(readOnly = true)
    public RatingStatistics getSellerRatingStatistics(Long sellerId) {
        User seller = userService.findById(sellerId);
        long total = ratingRepository.countTotalRatings(seller);
        long positive = ratingRepository.countPositiveRatings(seller);
        double average = getSellerAverageRating(sellerId);

        return RatingStatistics.builder()
                .totalRatings(total)
                .positiveRatings(positive)
                .positivePercentage(total > 0 ? (positive * 100.0 / total) : 0)
                .averageRating(average)
                .build();
    }

    @lombok.Builder
    @lombok.Data
    public static class RatingStatistics {
        private long totalRatings;
        private long positiveRatings;
        private double positivePercentage;
        private double averageRating;
    }
}