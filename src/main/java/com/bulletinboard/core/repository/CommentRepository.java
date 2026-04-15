package com.bulletinboard.core.repository;

import com.bulletinboard.core.entity.Comment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT c FROM Comment c JOIN FETCH c.user WHERE c.bulletin.id = :bulletinId")
    List<Comment> findCommentsWithUserByBulletinId(@Param("bulletinId") Long bulletinId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Comment c WHERE c.bulletin.id = :bulletinId")
    long countByBulletinId(@Param("bulletinId") Long bulletinId);
}