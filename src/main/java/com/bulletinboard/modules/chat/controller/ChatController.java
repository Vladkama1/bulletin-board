package com.bulletinboard.modules.chat.controller;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.chat.dto.ChatMessageDto;
import com.bulletinboard.modules.chat.dto.ChatRoomDto;
import com.bulletinboard.modules.chat.dto.SendMessageRequest;
import com.bulletinboard.modules.chat.entity.ChatRoom;
import com.bulletinboard.modules.chat.mapper.ChatMapper;
import com.bulletinboard.modules.chat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
@Slf4j
@Tag(name = "Чат", description = "Обмен сообщениями между пользователями")
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;
    private final ChatMapper chatMapper;

    @PostMapping("/room")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Создать или получить чат",
            description = "Создает новый чат с продавцом или возвращает существующий")
    public ResponseEntity<ChatRoomDto> getOrCreateChat(@Parameter(description = "ID объявления")
                                                       @RequestParam Long bulletinId,
                                                       @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        ChatRoom chatRoom = chatService.getOrCreateChatRoom(bulletinId, user.getId());

        ChatRoomDto chatRoomDto = chatMapper.toChatRoomDto(chatRoom, user.getId());

        return ResponseEntity.ok(chatRoomDto);
    }

    @PostMapping("/message")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Отправить сообщение",
            description = "Отправляет сообщение в указанный чат")
    public ResponseEntity<ChatMessageDto> sendMessage(
            @Valid @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        ChatMessageDto message = chatService.sendMessage(user.getId(), request);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/room/{roomId}/messages")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "История сообщений",
            description = "Получить историю сообщений в чате с пагинацией")
    public ResponseEntity<Page<ChatMessageDto>> getChatHistory(
            @PathVariable Long roomId,
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        User user = userService.findByEmail(userDetails.getUsername());
        log.info("=== ЗАПРОС ИСТОРИИ ЧАТА ===");
        log.info("User: {} (ID: {})", user.getEmail(), user.getId());
        log.info("Chat room ID: {}", roomId);

        try {
            Page<ChatMessageDto> messages = chatService.getChatHistory(roomId, user.getId(), pageable);

            int deliveredCount = chatService.markMessagesAsDelivered(roomId);
            log.info("Marked {} messages as delivered", deliveredCount);

            log.info("Успешно получено {} сообщений", messages.getTotalElements());
            return ResponseEntity.ok(messages);

        } catch (AccessDeniedException e) {
            log.error("Доступ запрещён: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при получении истории чата: {}", e.getMessage(), e);
            throw e;
        }
    }

    @GetMapping("/rooms")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Мои чаты",
            description = "Получить список всех чатов текущего пользователя")
    public ResponseEntity<Page<ChatRoomDto>> getMyChats(
            @RequestParam(required = false, defaultValue = "true") boolean onlyActive,
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(sort = "lastMessageAt", direction = Sort.Direction.DESC) Pageable pageable) {

        User user = userService.findByEmail(userDetails.getUsername());
        Page<ChatRoomDto> chats = chatService.getUserChats(user.getId(), onlyActive, pageable);
        return ResponseEntity.ok(chats);
    }

    @PostMapping("/room/{roomId}/read")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Отметить как прочитанные",
            description = "Отмечает все сообщения в чате как прочитанные")
    public ResponseEntity<Integer> markAsRead(
            @PathVariable Long roomId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        int count = chatService.markMessagesAsRead(roomId, user.getId());
        return ResponseEntity.ok(count);
    }

    @GetMapping("/unread/count")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Непрочитанные",
            description = "Получить количество непрочитанных сообщений")
    public ResponseEntity<Long> getUnreadCount(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());
        long count = chatService.getUnreadCount(user.getId());
        return ResponseEntity.ok(count);
    }
}