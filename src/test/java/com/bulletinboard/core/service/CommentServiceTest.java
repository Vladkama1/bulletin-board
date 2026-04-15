package com.bulletinboard.core.service;

import com.bulletinboard.core.dto.request.CommentRequest;
import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.Comment;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.exception.ResourceNotFoundException;
import com.bulletinboard.core.repository.CommentRepository;
import com.bulletinboard.modules.notification.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private BulletinService bulletinService;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CommentService commentService;

    private User user;
    private User otherUser;
    private Bulletin bulletin;
    private Comment comment;
    private CommentRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@example.com");

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setName("Other User");
        otherUser.setEmail("other@example.com");

        bulletin = new Bulletin();
        bulletin.setId(1L);
        bulletin.setTitle("Test Bulletin");
        bulletin.setUser(user);

        comment = new Comment();
        comment.setId(1L);
        comment.setContent("Test comment");
        comment.setUser(user);
        comment.setBulletin(bulletin);

        request = new CommentRequest();
        request.setContent("Test comment");
    }

    @Test
    void addComment_Success() {
        when(bulletinService.findById(1L)).thenReturn(bulletin);
        when(userService.findByEmail("test@example.com")).thenReturn(user);
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);

        Comment saved = commentService.addComment(1L, request, "test@example.com");

        assertThat(saved).isNotNull();
        assertThat(saved.getContent()).isEqualTo("Test comment");
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void addComment_SendsNotification_WhenNotOwner() {
        when(bulletinService.findById(1L)).thenReturn(bulletin);
        when(userService.findByEmail("other@example.com")).thenReturn(otherUser);
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);

        commentService.addComment(1L, request, "other@example.com");

        verify(notificationService).sendCommentNotification(
                eq(1L),
                eq(user.getEmail()),
                eq("Other User"),
                eq("Test Bulletin"),
                eq("Test comment"),
                eq(1L)
        );
    }

    @Test
    void addComment_DoesNotSendNotification_WhenOwner() {
        when(bulletinService.findById(1L)).thenReturn(bulletin);
        when(userService.findByEmail("test@example.com")).thenReturn(user);
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);

        commentService.addComment(1L, request, "test@example.com");

        verify(notificationService, never()).sendCommentNotification(any(), any(), any(), any(), any(), any());
    }

    @Test
    void deleteComment_Success_WhenUserIsOwner() {
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(userService.findByEmail("test@example.com")).thenReturn(user);
        doNothing().when(commentRepository).delete(comment);

        commentService.deleteComment(1L, "test@example.com");

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_Success_WhenUserIsAdmin() {
        User admin = new User();
        admin.setId(3L);
        admin.setEmail("admin@example.com");
        admin.setRole(User.Role.ADMIN);

        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(userService.findByEmail("admin@example.com")).thenReturn(admin);
        doNothing().when(commentRepository).delete(comment);

        commentService.deleteComment(1L, "admin@example.com");

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_ThrowsException_WhenUserNotOwnerAndNotAdmin() {
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(userService.findByEmail("other@example.com")).thenReturn(otherUser);

        assertThatThrownBy(() -> commentService.deleteComment(1L, "other@example.com"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("don't have permission");
    }

    @Test
    void findById_Success() {
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        Comment found = commentService.findById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1L);
    }

    @Test
    void findById_ThrowsException_WhenNotFound() {
        when(commentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Comment not found");
    }

    @Test
    void getBulletinComments_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10);

        when(commentRepository.findCommentsWithUserByBulletinId(eq(1L), any(Pageable.class)))
                .thenReturn(Collections.singletonList(comment));
        when(commentRepository.countByBulletinId(1L)).thenReturn(1L);

        Page<Comment> result = commentService.getBulletinComments(1L, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(commentRepository).findCommentsWithUserByBulletinId(eq(1L), any(Pageable.class));
        verify(commentRepository).countByBulletinId(1L);
    }

    @Test
    void getBulletinComments_ReturnsEmptyPage_WhenNoComments() {
        Pageable pageable = PageRequest.of(0, 10);

        when(commentRepository.findCommentsWithUserByBulletinId(eq(1L), any(Pageable.class)))
                .thenReturn(Collections.emptyList());
        when(commentRepository.countByBulletinId(1L)).thenReturn(0L);

        Page<Comment> result = commentService.getBulletinComments(1L, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.getContent()).isEmpty();
    }
}