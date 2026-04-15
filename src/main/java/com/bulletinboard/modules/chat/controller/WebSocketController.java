package com.bulletinboard.modules.chat.controller;

import com.bulletinboard.modules.chat.constants.ChatConstants;
import com.bulletinboard.modules.chat.dto.ChatMessageDto;
import com.bulletinboard.modules.chat.dto.SendMessageRequest;
import com.bulletinboard.modules.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Payload SendMessageRequest request,
            SimpMessageHeaderAccessor headerAccessor) {

        Principal principal = headerAccessor.getUser();
        if (principal == null) {
            log.error("User not authenticated");
            return;
        }

        try {
            Long userId = Long.parseLong(principal.getName());
            ChatMessageDto message = chatService.sendMessage(userId, request);

            messagingTemplate.convertAndSend(
                    ChatConstants.WS_DESTINATION_CHAT,
                    message
            );

        } catch (Exception e) {
            log.error("Error sending message via WebSocket", e);
        }
    }

    @MessageMapping("/chat.join")
    public void joinChat(
            @Payload Long chatRoomId,
            SimpMessageHeaderAccessor headerAccessor) {

        Principal principal = headerAccessor.getUser();
        if (principal == null) return;

        headerAccessor.getSessionAttributes().put("chatRoom", chatRoomId);
        headerAccessor.getSessionAttributes().put("userId", principal.getName());

        log.info("User {} joined chat {}", principal.getName(), chatRoomId);
    }

    @MessageMapping("/chat.typing")
    public void typing(
            @Payload Long chatRoomId,
            SimpMessageHeaderAccessor headerAccessor) {

        Principal principal = headerAccessor.getUser();
        if (principal == null) return;

        messagingTemplate.convertAndSend(
                "/topic/typing/" + chatRoomId,
                principal.getName()
        );
    }
}