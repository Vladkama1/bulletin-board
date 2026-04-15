package com.bulletinboard.modules.rating.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewDto {
    private Long id;
    private Long sellerId;
    private String sellerName;
    private Long buyerId;
    private String buyerName;
    private Long bulletinId;
    private String bulletinTitle;
    private String content;
    private Integer rating;
    private String status;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime moderatedAt;
}