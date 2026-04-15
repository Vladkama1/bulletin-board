package com.bulletinboard.modules.chat.service;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.BulletinService;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.chat.constants.ChatConstants;
import com.bulletinboard.modules.chat.dto.ChatMessageDto;
import com.bulletinboard.modules.chat.dto.ChatRoomDto;
import com.bulletinboard.modules.chat.dto.SendMessageRequest;
import com.bulletinboard.modules.chat.entity.ChatMessage;
import com.bulletinboard.modules.chat.entity.ChatRoom;
import com.bulletinboard.modules.chat.mapper.ChatMapper;
import com.bulletinboard.modules.chat.repository.ChatMessageRepository;
import com.bulletinboard.modules.chat.repository.ChatRoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserService userService;
    private final BulletinService bulletinService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMapper chatMapper;

    @Transactional
    public ChatRoom getOrCreateChatRoom(Long bulletinId, Long buyerId) {
        User buyer = userService.findById(buyerId);
        User seller = userService.findById(bulletinService.findById(bulletinId).getUser().getId());

        if (buyerId.equals(seller.getId())) {
            throw new IllegalArgumentException("Cannot chat with yourself");
        }

        return chatRoomRepository
                .findByBuyerAndSellerAndBulletinId(buyer, seller, bulletinId)
                .orElseGet(() -> createNewChatRoom(buyer, seller, bulletinId));
    }

    private ChatRoom createNewChatRoom(User buyer, User seller, Long bulletinId) {
        ChatRoom chatRoom = new ChatRoom();
        chatRoom.setBuyer(buyer);
        chatRoom.setSeller(seller);
        chatRoom.setBulletinId(bulletinId);
        chatRoom.setStatus(ChatConstants.CHAT_STATUS_ACTIVE);

        ChatRoom saved = chatRoomRepository.save(chatRoom);
        log.info("Created new chat room: {} between {} and {}",
                saved.getId(), buyer.getEmail(), seller.getEmail());
        return saved;
    }

    @Transactional
    public ChatMessageDto sendMessage(Long senderId, SendMessageRequest request) {
        ChatRoom chatRoom = chatRoomRepository.findById(request.getChatRoomId())
                .orElseThrow(() -> new RuntimeException("Chat room not found"));

        User sender = userService.findById(senderId);

        if (!chatRoom.getBuyer().getId().equals(senderId) &&
                !chatRoom.getSeller().getId().equals(senderId)) {
            throw new AccessDeniedException("You don't have access to this chat");
        }

        ChatMessage message = new ChatMessage();
        message.setChatRoom(chatRoom);
        message.setSender(sender);
        message.setContent(request.getContent());
        message.setType(request.getType() != null ? request.getType() : ChatConstants.MESSAGE_TYPE_TEXT);
        message.setStatus(ChatConstants.MESSAGE_STATUS_SENT);

        ChatMessage savedMessage = chatMessageRepository.save(message);

        chatRoom.setLastMessage(request.getContent());
        chatRoom.setLastMessageAt(LocalDateTime.now());
        chatRoomRepository.save(chatRoom);

        ChatMessageDto messageDto = chatMapper.toChatMessageDto(savedMessage);

        Long receiverId = chatRoom.getBuyer().getId().equals(senderId)
                ? chatRoom.getSeller().getId()
                : chatRoom.getBuyer().getId();

        messagingTemplate.convertAndSendToUser(
                receiverId.toString(),
                "/queue/private",
                messageDto
        );

        log.info("Message sent from {} to {}", sender.getEmail(), receiverId);
        return messageDto;
    }

    @Transactional(readOnly = true)
    public Page<ChatMessageDto> getChatHistory(Long chatRoomId, Long userId, Pageable pageable) {
        log.info("Getting chat history for room {} by user {}", chatRoomId, userId);

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new RuntimeException("Chat room not found with id: " + chatRoomId));

        checkAccess(chatRoom, userId);

        Page<ChatMessage> messages = chatMessageRepository
                .findByChatRoomOrderByCreatedAtDesc(chatRoom, pageable);

        log.info("Found {} messages for chat room {}", messages.getTotalElements(), chatRoomId);

        return messages.map(chatMapper::toChatMessageDto);
    }

    @Transactional
    public int markMessagesAsDelivered(Long chatRoomId) {
        log.info("Marking messages as delivered for chat room {}", chatRoomId);
        return chatMessageRepository.markAsDelivered(chatRoomId);
    }

    private void checkAccess(ChatRoom chatRoom, Long userId) {
        if (!chatRoom.getBuyer().getId().equals(userId) &&
                !chatRoom.getSeller().getId().equals(userId)) {

            String errorMsg = String.format(
                    "Access denied: User %d is not participant of chat room %d (buyer=%d, seller=%d)",
                    userId, chatRoom.getId(), chatRoom.getBuyer().getId(), chatRoom.getSeller().getId()
            );

            log.error(errorMsg);
            throw new AccessDeniedException(errorMsg);
        }
    }

    @Transactional(readOnly = true)
    public Page<ChatRoomDto> getUserChats(Long userId, boolean onlyActive, Pageable pageable) {
        Page<ChatRoom> chats = onlyActive
                ? chatRoomRepository.findActiveByUserId(userId, pageable)
                : chatRoomRepository.findAllByUserId(userId, pageable);

        return chats.map(chat -> {
            ChatRoomDto dto = chatMapper.toChatRoomDto(chat, userId);

            Page<ChatMessage> recentMessages = chatMessageRepository
                    .findByChatRoomOrderByCreatedAtDesc(chat, Pageable.ofSize(3));

            dto.setRecentMessages(recentMessages.map(chatMapper::toChatMessageDto).getContent());
            return dto;
        });
    }

    @Transactional
    public int markMessagesAsRead(Long chatRoomId, Long userId) {
        return chatMessageRepository.markAsRead(chatRoomId, userId);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        try {
            log.info("Getting unread count for user: {}", userId);
            long count = chatMessageRepository.countUnreadMessages(userId);
            log.info("User {} has {} unread messages", userId, count);
            return count;
        } catch (Exception e) {
            log.error("Error getting unread count for user: {}", userId, e);
            throw e;
        }
    }
}