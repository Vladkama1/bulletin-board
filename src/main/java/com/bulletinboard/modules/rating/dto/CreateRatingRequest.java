package com.bulletinboard.modules.rating.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class CreateRatingRequest {

    @NotNull(message = "Seller ID is required")
    private Long sellerId;

    private Long bulletinId;

    @NotNull(message = "Score is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer score;

    private String comment;

    private String type = "SELLER";
}