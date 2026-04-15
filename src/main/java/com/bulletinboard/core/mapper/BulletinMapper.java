package com.bulletinboard.core.mapper;

import com.bulletinboard.core.dto.response.BulletinResponse;
import com.bulletinboard.core.entity.Bulletin;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class BulletinMapper {

    public BulletinResponse toResponse(Bulletin bulletin) {
        if (bulletin == null) {
            return null;
        }

        BulletinResponse response = BulletinResponse.builder()
                .id(bulletin.getId())
                .title(bulletin.getTitle())
                .description(bulletin.getDescription())
                .price(bulletin.getPrice())
                .contacts(bulletin.getContacts())
                .userId(bulletin.getUser().getId())
                .userName(bulletin.getUser().getName())
                .categoryId(bulletin.getCategory().getId())
                .categoryName(bulletin.getCategory().getName())
                .views(bulletin.getViews())
                .createdAt(bulletin.getCreatedAt())
                .updatedAt(bulletin.getUpdatedAt())
                .build();

        response.setImageUrls(
                bulletin.getImages() != null
                        ? bulletin.getImages().stream()
                        .map(image -> "/api/images/" + image.getId())
                        .collect(Collectors.toList())
                        : new ArrayList<>()
        );

        response.setCommentCount(
                bulletin.getComments() != null
                        ? (long) bulletin.getComments().size()
                        : 0L
        );

        return response;
    }
}
