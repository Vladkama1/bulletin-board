package com.bulletinboard.core.mapper;

import com.bulletinboard.core.dto.response.CommentResponse;
import com.bulletinboard.core.entity.Comment;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    public CommentResponse toResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setContent(comment.getContent());
        response.setUserId(comment.getUser().getId());
        response.setUserName(comment.getUser().getName());
        response.setBulletinId(comment.getBulletin().getId());
        response.setCreatedAt(comment.getCreatedAt());
        return response;
    }
}
