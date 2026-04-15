package com.bulletinboard.modules.notification.producer;

import com.bulletinboard.modules.notification.config.RabbitMQConfig;
import com.bulletinboard.modules.notification.dto.NotificationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendNotification(NotificationDto notification) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_KEY,
                    notification
            );
            log.info("Notification sent to queue for: {}", notification.getEmail());
        } catch (Exception e) {
            log.error("Failed to send notification to queue", e);
        }
    }
}