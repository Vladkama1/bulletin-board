package com.bulletinboard.modules.rating.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CreateReviewRequest {

    @NotNull(message = "Seller ID is required")
    private Long sellerId;

    private Long bulletinId;

    @NotBlank(message = "Review content is required")
    private String content;

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;
}