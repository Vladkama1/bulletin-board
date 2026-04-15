package com.bulletinboard.modules.chat.mapper;

import com.bulletinboard.modules.chat.dto.ChatMessageDto;
import com.bulletinboard.modules.chat.dto.ChatRoomDto;
import com.bulletinboard.modules.chat.entity.ChatMessage;
import com.bulletinboard.modules.chat.entity.ChatRoom;
import org.springframework.stereotype.Component;

@Component
public class ChatMapper {

    public ChatMessageDto toChatMessageDto(ChatMessage message) {
        return ChatMessageDto.builder()
                .id(message.getId())
                .chatRoomId(message.getChatRoom().getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getName())
                .content(message.getContent())
                .type(message.getType())
                .status(message.getStatus())
                .fileUrl(message.getFileUrl())
                .createdAt(message.getCreatedAt())
                .deliveredAt(message.getDeliveredAt())
                .readAt(message.getReadAt())
                .build();
    }

    public ChatRoomDto toChatRoomDto(ChatRoom chatRoom, Long currentUserId) {
        ChatRoomDto dto = ChatRoomDto.builder()
                .id(chatRoom.getId())
                .buyerId(chatRoom.getBuyer().getId())
                .buyerName(chatRoom.getBuyer().getName())
                .sellerId(chatRoom.getSeller().getId())
                .sellerName(chatRoom.getSeller().getName())
                .bulletinId(chatRoom.getBulletinId())
                .status(chatRoom.getStatus())
                .lastMessage(chatRoom.getLastMessage())
                .lastMessageAt(chatRoom.getLastMessageAt())
                .createdAt(chatRoom.getCreatedAt())
                .build();

        if (currentUserId.equals(chatRoom.getBuyer().getId())) {
            dto.setOtherParticipantId(chatRoom.getSeller().getId());
            dto.setOtherParticipantName(chatRoom.getSeller().getName());
        } else {
            dto.setOtherParticipantId(chatRoom.getBuyer().getId());
            dto.setOtherParticipantName(chatRoom.getBuyer().getName());
        }

        return dto;
    }
}
