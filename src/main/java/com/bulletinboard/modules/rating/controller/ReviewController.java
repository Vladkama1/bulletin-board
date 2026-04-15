package com.bulletinboard.modules.rating.controller;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.rating.dto.CreateReviewRequest;
import com.bulletinboard.modules.rating.dto.ReviewDto;
import com.bulletinboard.modules.rating.service.ReviewService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Отзывы", description = "Управление отзывами о продавцах")
@SecurityRequirement(name = "bearerAuth")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Оставить отзыв", description = "Оставить текстовый отзыв о продавце")
    public ResponseEntity<ReviewDto> createReview(
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        ReviewDto review = reviewService.createReview(user.getId(), request);
        return ResponseEntity.ok(review);
    }

    @GetMapping("/sellers/{sellerId}")
    @Operation(summary = "Отзывы о продавце", description = "Получить все отзывы о продавце")
    public ResponseEntity<Page<ReviewDto>> getSellerReviews(
            @PathVariable Long sellerId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<ReviewDto> reviews = reviewService.getSellerReviews(sellerId, pageable);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ожидающие отзывы", description = "Получить список отзывов, ожидающих модерации")
    public ResponseEntity<Page<ReviewDto>> getPendingReviews(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<ReviewDto> reviews = reviewService.getPendingReviews(pageable);
        return ResponseEntity.ok(reviews);
    }

    @PutMapping("/admin/{reviewId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Одобрить отзыв", description = "Одобрить отзыв после модерации")
    public ResponseEntity<ReviewDto> approveReview(
            @PathVariable Long reviewId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        ReviewDto review = reviewService.moderateReview(reviewId, user.getId(), "APPROVED", null);
        return ResponseEntity.ok(review);
    }

    @PutMapping("/admin/{reviewId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Отклонить отзыв", description = "Отклонить отзыв с указанием причины")
    public ResponseEntity<ReviewDto> rejectReview(
            @PathVariable Long reviewId,
            @RequestParam String reason,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        ReviewDto review = reviewService.moderateReview(reviewId, user.getId(), "REJECTED", reason);
        return ResponseEntity.ok(review);
    }

    @GetMapping("/sellers/{sellerId}/average-rating")
    @Operation(summary = "Средний рейтинг из отзывов", description = "Получить средний рейтинг продавца из одобренных отзывов")
    public ResponseEntity<Double> getSellerAverageRatingFromReviews(@PathVariable Long sellerId) {
        double average = reviewService.getSellerRatingFromReviews(sellerId);
        return ResponseEntity.ok(average);
    }
}