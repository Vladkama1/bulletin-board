package com.bulletinboard.modules.notification.consumer;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.notification.dto.NotificationDto;
import com.bulletinboard.modules.notification.entity.Notification;
import com.bulletinboard.modules.notification.repository.NotificationRepository;
import com.bulletinboard.modules.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailService emailService;
    private final NotificationRepository notificationRepository;
    private final UserService userService;

    @RabbitListener(queues = "notification.queue")
    @Transactional
    public void consumeNotification(NotificationDto dto) {
        log.info("Processing notification for: {}", dto.getEmail());

        User user = userService.findById(dto.getUserId());

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setEmail(dto.getEmail());
        notification.setSubject(dto.getSubject());
        notification.setContent(dto.getContent());
        notification.setType(dto.getType());
        notification.setStatus("PENDING");

        try {
            notification = notificationRepository.save(notification);

            boolean sent = emailService.sendEmail(
                    dto.getEmail(),
                    dto.getSubject(),
                    dto.getContent()
            );

            if (sent) {
                notification.setStatus("SENT");
                notification.setSentAt(LocalDateTime.now());
                log.info("Email sent to: {}", dto.getEmail());
            } else {
                throw new RuntimeException("Failed to send email");
            }

        } catch (Exception e) {
            log.error("Failed to process notification", e);
            notification.setStatus("FAILED");
            notification.setErrorMessage(e.getMessage());
            notification.setAttemptCount(notification.getAttemptCount() + 1);
        }

        notificationRepository.save(notification);
    }
}