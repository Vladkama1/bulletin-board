package com.bulletinboard.core.service;

import com.bulletinboard.core.dto.request.CommentRequest;
import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.Comment;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.exception.ResourceNotFoundException;
import com.bulletinboard.core.repository.CommentRepository;
import com.bulletinboard.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final BulletinService bulletinService;
    private final UserService userService;
    private final NotificationService notificationService;


    @Transactional
    public Comment addComment(Long bulletinId, CommentRequest request, String userEmail) {
        Bulletin bulletin = bulletinService.findById(bulletinId);
        User user = userService.findByEmail(userEmail);

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setBulletin(bulletin);
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);

        if (!bulletin.getUser().getId().equals(user.getId())) {
            notificationService.sendCommentNotification(
                    bulletin.getUser().getId(),
                    bulletin.getUser().getEmail(),
                    user.getName(),
                    bulletin.getTitle(),
                    request.getContent(),
                    bulletin.getId()
            );
        }

        return savedComment;
    }

    @Transactional
    public void deleteComment(Long commentId, String userEmail) {
        Comment comment = findById(commentId);
        User user = userService.findByEmail(userEmail);

        if (!comment.getUser().getId().equals(user.getId()) &&
                !user.getRole().equals(User.Role.ADMIN)) {
            throw new RuntimeException("You don't have permission to delete this comment");
        }

        commentRepository.delete(comment);
    }

    public Comment findById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Comment> getBulletinComments(Long bulletinId, Pageable pageable) {
        List<Comment> comments = commentRepository.findCommentsWithUserByBulletinId(bulletinId, pageable);
        long total = commentRepository.countByBulletinId(bulletinId);
        return new PageImpl<>(comments, pageable, total);
    }
}