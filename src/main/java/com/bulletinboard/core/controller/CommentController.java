package com.bulletinboard.core.controller;

import com.bulletinboard.core.dto.request.CommentRequest;
import com.bulletinboard.core.dto.response.CommentResponse;
import com.bulletinboard.core.entity.Comment;
import com.bulletinboard.core.mapper.CommentMapper;
import com.bulletinboard.core.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Комментарии", description = "Управление комментариями к объявлениям")
public class CommentController {

    private final CommentService commentService;
    private final CommentMapper commentMapper;

    @GetMapping("/bulletin/{bulletinId}")
    @Operation(summary = "Получить комментарии к объявлению public", description = "Публичный доступ к комментариям")
    public ResponseEntity<Page<CommentResponse>> getBulletinComments(
            @Parameter(description = "ID объявления", required = true, example = "1")
            @PathVariable Long bulletinId,

            @Parameter(description = "Параметры пагинации и сортировки")
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Comment> comments = commentService.getBulletinComments(bulletinId, pageable);
        Page<CommentResponse> response = comments.map(commentMapper::toResponse);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bulletin/{bulletinId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Добавить комментарий", description = "Только для авторизованных пользователей")
    public ResponseEntity<CommentResponse> addComment(
            @Parameter(description = "ID объявления", required = true, example = "1")
            @PathVariable Long bulletinId,

            @Parameter(description = "Текст комментария", required = true)
            @Valid @RequestBody CommentRequest request,

            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        Comment comment = commentService.addComment(bulletinId, request, userDetails.getUsername());
        return ResponseEntity.ok(commentMapper.toResponse(comment));
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Удалить комментарий", description = "Только для автора комментария или администратора")
    public ResponseEntity<?> deleteComment(
            @Parameter(description = "ID комментария", required = true, example = "1")
            @PathVariable Long commentId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        commentService.deleteComment(commentId, userDetails.getUsername());
        return ResponseEntity.ok("Comment deleted successfully");
    }
}