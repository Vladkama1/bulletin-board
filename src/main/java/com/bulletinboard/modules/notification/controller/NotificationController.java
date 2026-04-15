package com.bulletinboard.modules.notification.controller;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.notification.dto.NotificationDto;
import com.bulletinboard.modules.notification.entity.Notification;
import com.bulletinboard.modules.notification.mapper.NotificationMapper;
import com.bulletinboard.modules.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Уведомления", description = "Управление уведомлениями пользователей")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;
    private final NotificationMapper notificationMapper;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<NotificationDto>> getMyNotifications(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        User user = userService.findByEmail(userDetails.getUsername());
        Page<Notification> notifications = notificationService.getUserNotifications(user.getId(), pageable);

        Page<NotificationDto> dtos = notifications.map(notificationMapper::toDto);

        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/test/welcome/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Тестовая отправка приветственного письма ADMIN",
            description = "Отправляет приветственное письмо указанному пользователю (только для ADMIN)")
    public ResponseEntity<String> testWelcome(@PathVariable Long userId) {
        notificationService.sendWelcomeEmail(userId);
        return ResponseEntity.ok("Welcome email queued");
    }
}