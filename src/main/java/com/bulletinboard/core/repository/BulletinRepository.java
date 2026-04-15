package com.bulletinboard.core.repository;

import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BulletinRepository extends JpaRepository<Bulletin, Long> {

    @Query("SELECT b FROM Bulletin b JOIN FETCH b.user WHERE b.user = :user")
    List<Bulletin> findBulletinsByUser(@Param("user") User user, Pageable pageable);

    long countByUser(User user);

    @Query("SELECT DISTINCT b FROM Bulletin b " +
            "JOIN FETCH b.user " +
            "JOIN FETCH b.category " +
            "WHERE (:categoryId IS NULL OR b.category.id = :categoryId) " +
            "AND (:searchTerm IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(b.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
            "AND (:minPrice IS NULL OR b.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR b.price <= :maxPrice)")
    List<Bulletin> searchBulletinsData(
            @Param("categoryId") Long categoryId,
            @Param("searchTerm") String searchTerm,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            Pageable pageable);

    @Query("SELECT COUNT(b) FROM Bulletin b WHERE " +
            "(:categoryId IS NULL OR b.category.id = :categoryId) AND " +
            "(:searchTerm IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(b.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
            "(:minPrice IS NULL OR b.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR b.price <= :maxPrice)")
    long countBulletins(
            @Param("categoryId") Long categoryId,
            @Param("searchTerm") String searchTerm,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice);

    @Query("SELECT b FROM Bulletin b " +
            "JOIN FETCH b.user " +
            "JOIN FETCH b.category " +
            "WHERE b.id = :id")
    Bulletin findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT b FROM Bulletin b " +
            "JOIN FETCH b.user " +
            "JOIN FETCH b.category " +
            "WHERE (:categoryId IS NULL OR b.category.id = :categoryId) AND " +
            "(:searchTerm IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
            "(:minPrice IS NULL OR b.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR b.price <= :maxPrice) AND " +
            "(b.createdAt < :lastCreatedAt OR (b.createdAt = :lastCreatedAt AND b.id < :lastId)) " +
            "ORDER BY b.createdAt DESC, b.id DESC")
    List<Bulletin> findNextPage(
            @Param("categoryId") Long categoryId,
            @Param("searchTerm") String searchTerm,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("lastCreatedAt") LocalDateTime lastCreatedAt,
            @Param("lastId") Long lastId,
            Pageable pageable);

    @Query("SELECT b FROM Bulletin b " +
            "JOIN FETCH b.user " +
            "JOIN FETCH b.category " +
            "WHERE (:categoryId IS NULL OR b.category.id = :categoryId) AND " +
            "(:searchTerm IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
            "(:minPrice IS NULL OR b.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR b.price <= :maxPrice) AND " +
            "(b.createdAt > :lastCreatedAt OR (b.createdAt = :lastCreatedAt AND b.id > :lastId)) " +
            "ORDER BY b.createdAt ASC, b.id ASC")
    List<Bulletin> findPreviousPage(
            @Param("categoryId") Long categoryId,
            @Param("searchTerm") String searchTerm,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("lastCreatedAt") LocalDateTime lastCreatedAt,
            @Param("lastId") Long lastId,
            Pageable pageable);
}