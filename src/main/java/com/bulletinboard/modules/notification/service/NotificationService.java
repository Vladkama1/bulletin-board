package com.bulletinboard.modules.notification.service;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.notification.dto.NotificationDto;
import com.bulletinboard.modules.notification.entity.Notification;
import com.bulletinboard.modules.notification.producer.NotificationProducer;
import com.bulletinboard.modules.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationProducer notificationProducer;
    private final NotificationRepository notificationRepository;
    private final UserService userService;

    @Value("${app.base-url}")
    private String baseUrl;

    public void sendWelcomeEmail(Long userId) {
        User user = userService.findById(userId);

        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Спасибо за регистрацию на нашей доске объявлений.\n\n" +
                        "Теперь вы можете:\n" +
                        "- Создавать объявления\n" +
                        "- Комментировать\n" +
                        "- Общаться с продавцами\n\n" +
                        "С уважением,\n" +
                        "Команда Bulletin Board",
                user.getName()
        );

        NotificationDto dto = NotificationDto.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .subject("Добро пожаловать на Bulletin Board!")
                .content(text)
                .type("WELCOME")
                .build();

        notificationProducer.sendNotification(dto);
    }

    public void sendCommentNotification(Long ownerId, String ownerEmail,
                                        String commentAuthor, String bulletinTitle,
                                        String commentContent, Long bulletinId) {

        String text = String.format(
                "Здравствуйте!\n\n" +
                        "Пользователь %s оставил комментарий к вашему объявлению \"%s\":\n\n" +
                        "\"%s\"\n\n" +
                        "Ссылка: http://localhost:8080/api/bulletins/public/%d\n\n" +
                        "С уважением,\n" +
                        "Команда Bulletin Board",
                commentAuthor, bulletinTitle, commentContent, bulletinId
        );

        NotificationDto dto = NotificationDto.builder()
                .userId(ownerId)
                .email(ownerEmail)
                .subject("Новый комментарий к объявлению")
                .content(text)
                .type("COMMENT")
                .build();

        notificationProducer.sendNotification(dto);
    }

    public void sendPasswordResetEmail(Long userId, String email, String name, String token) {
        String resetLink = baseUrl + "/reset-password?token=" + token;

        String subject = "Восстановление пароля - Bulletin Board";
        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Вы запросили восстановление пароля на доске объявлений Bulletin Board.\n\n" +
                        "Для создания нового пароля перейдите по ссылке:\n%s\n\n" +
                        "Ссылка действительна в течение 24 часов.\n\n" +
                        "Если вы не запрашивали восстановление пароля, просто проигнорируйте это письмо.\n\n" +
                        "С уважением,\nКоманда Bulletin Board",
                name, resetLink
        );

        NotificationDto dto = NotificationDto.builder()
                .userId(userId)
                .email(email)
                .subject(subject)
                .content(text)
                .type("PASSWORD_RESET")
                .build();

        notificationProducer.sendNotification(dto);
    }

    public void sendPasswordChangedNotification(Long userId, String email, String name) {
        String subject = "Пароль изменён - Bulletin Board";
        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Ваш пароль на доске объявлений Bulletin Board был успешно изменён.\n\n" +
                        "Если это были не вы, немедленно свяжитесь с администрацией.\n\n" +
                        "С уважением,\nКоманда Bulletin Board",
                name
        );

        NotificationDto dto = NotificationDto.builder()
                .userId(userId)
                .email(email)
                .subject(subject)
                .content(text)
                .type("PASSWORD_CHANGED")
                .build();

        notificationProducer.sendNotification(dto);
    }

    public void sendPasswordResetSuccessNotification(Long userId, String email, String name) {
        String subject = "Пароль успешно сброшен - Bulletin Board";
        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Ваш пароль на доске объявлений Bulletin Board был успешно сброшен.\n\n" +
                        "Вы можете войти в систему, используя новый пароль.\n\n" +
                        "С уважением,\nКоманда Bulletin Board",
                name
        );

        NotificationDto dto = NotificationDto.builder()
                .userId(userId)
                .email(email)
                .subject(subject)
                .content(text)
                .type("PASSWORD_RESET_SUCCESS")
                .build();

        notificationProducer.sendNotification(dto);
    }

    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        User user = userService.findById(userId);
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }
}