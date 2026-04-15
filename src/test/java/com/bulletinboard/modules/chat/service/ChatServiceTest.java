package com.bulletinboard.modules.chat.service;

import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.service.BulletinService;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.chat.dto.ChatMessageDto;
import com.bulletinboard.modules.chat.dto.SendMessageRequest;
import com.bulletinboard.modules.chat.entity.ChatMessage;
import com.bulletinboard.modules.chat.entity.ChatRoom;
import com.bulletinboard.modules.chat.mapper.ChatMapper;
import com.bulletinboard.modules.chat.repository.ChatMessageRepository;
import com.bulletinboard.modules.chat.repository.ChatRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatRoomRepository chatRoomRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private UserService userService;

    @Mock
    private BulletinService bulletinService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private ChatMapper chatMapper;

    @InjectMocks
    private ChatService chatService;

    private User buyer;
    private User seller;
    private Bulletin bulletin;
    private ChatRoom chatRoom;
    private SendMessageRequest request;

    @BeforeEach
    void setUp() {
        buyer = new User();
        buyer.setId(1L);
        buyer.setEmail("buyer@example.com");
        buyer.setName("Buyer");

        seller = new User();
        seller.setId(2L);
        seller.setEmail("seller@example.com");
        seller.setName("Seller");

        bulletin = new Bulletin();
        bulletin.setId(1L);
        bulletin.setUser(seller);

        chatRoom = new ChatRoom();
        chatRoom.setId(1L);
        chatRoom.setBuyer(buyer);
        chatRoom.setSeller(seller);
        chatRoom.setBulletinId(1L);
        chatRoom.setStatus("ACTIVE");

        request = new SendMessageRequest();
        request.setChatRoomId(1L);
        request.setContent("Hello");
        request.setType("TEXT");
    }

    @Test
    void getOrCreateChatRoom_CreatesNewRoom_WhenNotExists() {
        when(bulletinService.findById(1L)).thenReturn(bulletin);
        when(userService.findById(1L)).thenReturn(buyer);
        when(userService.findById(2L)).thenReturn(seller);
        when(chatRoomRepository.findByBuyerAndSellerAndBulletinId(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(chatRoomRepository.save(any(ChatRoom.class))).thenReturn(chatRoom);

        ChatRoom result = chatService.getOrCreateChatRoom(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(chatRoomRepository).save(any(ChatRoom.class));
    }

    @Test
    void getOrCreateChatRoom_ReturnsExistingRoom_WhenExists() {
        when(bulletinService.findById(1L)).thenReturn(bulletin);
        when(userService.findById(1L)).thenReturn(buyer);
        when(userService.findById(2L)).thenReturn(seller);
        when(chatRoomRepository.findByBuyerAndSellerAndBulletinId(any(), any(), any()))
                .thenReturn(Optional.of(chatRoom));

        ChatRoom result = chatService.getOrCreateChatRoom(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(chatRoomRepository, never()).save(any(ChatRoom.class));
    }

    @Test
    void sendMessage_Success() {
        when(chatRoomRepository.findById(1L)).thenReturn(Optional.of(chatRoom));
        when(userService.findById(1L)).thenReturn(buyer);
        when(chatMessageRepository.save(any(ChatMessage.class))).thenReturn(new ChatMessage());
        when(chatRoomRepository.save(any(ChatRoom.class))).thenReturn(chatRoom);
        when(chatMapper.toChatMessageDto(any(ChatMessage.class))).thenReturn(new ChatMessageDto());

        chatService.sendMessage(1L, request);

        verify(chatMessageRepository).save(any(ChatMessage.class));
        verify(chatRoomRepository).save(any(ChatRoom.class));
        verify(messagingTemplate).convertAndSendToUser(anyString(), anyString(), any());
    }

    @Test
    void getUnreadCount_ReturnsCount() {
        when(chatMessageRepository.countUnreadMessages(1L)).thenReturn(5L);

        long count = chatService.getUnreadCount(1L);

        assertThat(count).isEqualTo(5L);
        verify(chatMessageRepository).countUnreadMessages(1L);
    }

    @Test
    void getUnreadCount_ReturnsZero_WhenException() {
        when(chatMessageRepository.countUnreadMessages(1L)).thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> chatService.getUnreadCount(1L))
                .isInstanceOf(RuntimeException.class);
    }
}