package com.bulletinboard.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BulletinResponse {
    private Long id;
    private String title;
    private String description;
    private Double price;
    private String contacts;
    private Long userId;
    private String userName;
    private Long categoryId;
    private String categoryName;
    private List<String> imageUrls;
    private Integer views;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long commentCount;
}