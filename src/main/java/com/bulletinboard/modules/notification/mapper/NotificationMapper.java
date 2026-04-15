package com.bulletinboard.modules.notification.mapper;

import com.bulletinboard.modules.notification.dto.NotificationDto;
import com.bulletinboard.modules.notification.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationDto toDto(Notification notification) {
        if (notification == null) {
            return null;
        }

        return NotificationDto.builder()
                .userId(notification.getUser() != null ? notification.getUser().getId() : null)
                .email(notification.getEmail())
                .subject(notification.getSubject())
                .content(notification.getContent())
                .type(notification.getType())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .sentAt(notification.getSentAt())
                .build();
    }
}