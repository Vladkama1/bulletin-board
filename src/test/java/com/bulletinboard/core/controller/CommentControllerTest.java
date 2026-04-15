package com.bulletinboard.core.controller;

import com.bulletinboard.core.dto.request.CommentRequest;
import com.bulletinboard.core.dto.response.CommentResponse;
import com.bulletinboard.core.entity.Comment;
import com.bulletinboard.core.mapper.CommentMapper;
import com.bulletinboard.core.service.CommentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CommentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CommentService commentService;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentController commentController;

    private ObjectMapper objectMapper = new ObjectMapper();
    private Comment comment;
    private CommentResponse commentResponse;
    private CommentRequest commentRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(commentController).build();

        comment = new Comment();
        comment.setId(1L);
        comment.setContent("Test comment");
        comment.setCreatedAt(LocalDateTime.now());

        commentResponse = CommentResponse.builder()
                .id(1L)
                .content("Test comment")
                .userId(1L)
                .userName("Test User")
                .bulletinId(1L)
                .createdAt(LocalDateTime.now())
                .build();

        commentRequest = new CommentRequest();
        commentRequest.setContent("Test comment");
    }

    @Test
    @WithMockUser
    void addComment_ValidationError_WhenContentEmpty() throws Exception {
        commentRequest.setContent("");

        mockMvc.perform(post("/api/comments/bulletin/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(commentRequest)))
                .andExpect(status().isBadRequest());
    }
}