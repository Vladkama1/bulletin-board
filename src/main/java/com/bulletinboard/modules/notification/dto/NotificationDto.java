package com.bulletinboard.modules.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long id;
    private Long userId;
    private String email;
    private String subject;
    private String content;
    private String type;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
}