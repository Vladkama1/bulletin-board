package com.bulletinboard.modules.rating.controller;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.rating.dto.CreateRatingRequest;
import com.bulletinboard.modules.rating.dto.RatingDto;
import com.bulletinboard.modules.rating.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@Tag(name = "Рейтинги", description = "Управление рейтингами продавцов")
@SecurityRequirement(name = "bearerAuth")
public class RatingController {

    private final RatingService ratingService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Оценить продавца", description = "Оставить оценку продавцу (1-5 звёзд)")
    public ResponseEntity<RatingDto> createRating(
            @Valid @RequestBody CreateRatingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        RatingDto rating = ratingService.createRating(user.getId(), request);
        return ResponseEntity.ok(rating);
    }

    @GetMapping("/sellers/{sellerId}")
    @Operation(summary = "Рейтинги продавца", description = "Получить все оценки продавца")
    public ResponseEntity<Page<RatingDto>> getSellerRatings(
            @PathVariable Long sellerId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<RatingDto> ratings = ratingService.getSellerRatings(sellerId, pageable);
        return ResponseEntity.ok(ratings);
    }

    @GetMapping("/sellers/{sellerId}/average")
    @Operation(summary = "Средний рейтинг", description = "Получить средний рейтинг продавца")
    public ResponseEntity<Double> getSellerAverageRating(@PathVariable Long sellerId) {
        Double average = ratingService.getSellerAverageRating(sellerId);
        return ResponseEntity.ok(average);
    }

    @GetMapping("/sellers/{sellerId}/statistics")
    @Operation(summary = "Статистика рейтинга", description = "Получить статистику рейтинга продавца")
    public ResponseEntity<RatingService.RatingStatistics> getSellerRatingStatistics(
            @PathVariable Long sellerId) {

        RatingService.RatingStatistics stats = ratingService.getSellerRatingStatistics(sellerId);
        return ResponseEntity.ok(stats);
    }
}