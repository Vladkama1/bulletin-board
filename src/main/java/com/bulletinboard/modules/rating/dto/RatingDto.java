package com.bulletinboard.modules.rating.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RatingDto {
    private Long id;
    private Long sellerId;
    private String sellerName;
    private Long raterId;
    private String raterName;
    private Long bulletinId;
    private String bulletinTitle;
    private Integer score;
    private String type;
    private String comment;
    private boolean verified;
    private LocalDateTime createdAt;
}