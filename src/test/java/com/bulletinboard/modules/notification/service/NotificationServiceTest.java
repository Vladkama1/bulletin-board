package com.bulletinboard.modules.notification.service;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.notification.dto.NotificationDto;
import com.bulletinboard.modules.notification.entity.Notification;
import com.bulletinboard.modules.notification.producer.NotificationProducer;
import com.bulletinboard.modules.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationProducer notificationProducer;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private NotificationService notificationService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@example.com");
    }

    @Test
    void sendWelcomeEmail_SendsNotification() {
        when(userService.findById(1L)).thenReturn(user);

        notificationService.sendWelcomeEmail(1L);

        ArgumentCaptor<NotificationDto> captor = ArgumentCaptor.forClass(NotificationDto.class);
        verify(notificationProducer).sendNotification(captor.capture());

        NotificationDto dto = captor.getValue();
        assertThat(dto.getUserId()).isEqualTo(1L);
        assertThat(dto.getEmail()).isEqualTo("test@example.com");
        assertThat(dto.getType()).isEqualTo("WELCOME");
    }

    @Test
    void sendCommentNotification_SendsNotification() {
        notificationService.sendCommentNotification(1L, "test@example.com",
                "Author", "Bulletin Title", "Comment content", 1L);

        verify(notificationProducer).sendNotification(any(NotificationDto.class));
    }

    @Test
    void sendPasswordResetEmail_SendsNotification() {
        notificationService.sendPasswordResetEmail(1L, "test@example.com", "Test User", "token123");

        verify(notificationProducer).sendNotification(any(NotificationDto.class));
    }

    @Test
    void getUserNotifications_ReturnsPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        Notification notification = new Notification();
        notification.setUser(user);

        Page<Notification> page = new PageImpl<>(Collections.singletonList(notification));

        when(userService.findById(1L)).thenReturn(user);
        when(notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable)).thenReturn(page);

        Page<Notification> result = notificationService.getUserNotifications(1L, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
    }
}