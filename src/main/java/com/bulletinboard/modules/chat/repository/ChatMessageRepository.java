package com.bulletinboard.modules.chat.repository;

import com.bulletinboard.modules.chat.entity.ChatMessage;
import com.bulletinboard.modules.chat.entity.ChatRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    Page<ChatMessage> findByChatRoomOrderByCreatedAtDesc(ChatRoom chatRoom, Pageable pageable);

    @Query("SELECT COUNT(cm) FROM ChatMessage cm " +
            "WHERE cm.chatRoom.id IN (" +
            "   SELECT cr.id FROM ChatRoom cr " +
            "   WHERE cr.buyer.id = :userId OR cr.seller.id = :userId" +
            ") " +
            "AND cm.sender.id != :userId " +
            "AND cm.status = 'SENT'")
    long countUnreadMessages(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE ChatMessage cm SET cm.status = 'READ', cm.readAt = CURRENT_TIMESTAMP " +
            "WHERE cm.chatRoom.id = :roomId AND cm.sender.id != :userId AND cm.status != 'READ'")
    int markAsRead(@Param("roomId") Long roomId, @Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE ChatMessage cm SET cm.status = 'DELIVERED', cm.deliveredAt = CURRENT_TIMESTAMP " +
            "WHERE cm.chatRoom.id = :roomId AND cm.status = 'SENT'")
    int markAsDelivered(@Param("roomId") Long roomId);
}