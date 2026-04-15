package com.bulletinboard.modules.chat.repository;

import com.bulletinboard.core.entity.User;
import com.bulletinboard.modules.chat.entity.ChatRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findByBuyerAndSellerAndBulletinId(User buyer, User seller, Long bulletinId);

    @Query("SELECT cr FROM ChatRoom cr WHERE cr.buyer.id = :userId OR cr.seller.id = :userId ORDER BY cr.lastMessageAt DESC")
    Page<ChatRoom> findAllByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT cr FROM ChatRoom cr WHERE (cr.buyer.id = :userId OR cr.seller.id = :userId) AND cr.status = 'ACTIVE'")
    Page<ChatRoom> findActiveByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT COUNT(cr) > 0 FROM ChatRoom cr WHERE cr.id = :roomId AND (cr.buyer.id = :userId OR cr.seller.id = :userId)")
    boolean hasAccess(@Param("roomId") Long roomId, @Param("userId") Long userId);
}