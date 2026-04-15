package com.bulletinboard.core.service;

import com.bulletinboard.core.dto.request.BulletinRequest;
import com.bulletinboard.core.dto.request.CursorRequest;
import com.bulletinboard.core.dto.response.BulletinResponse;
import com.bulletinboard.core.dto.response.CursorResponse;
import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.Category;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.exception.ResourceNotFoundException;
import com.bulletinboard.core.mapper.BulletinMapper;
import com.bulletinboard.core.repository.BulletinRepository;
import com.bulletinboard.core.util.CursorUtil;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulletinService {

    private final BulletinRepository bulletinRepository;
    private final UserService userService;
    private final CategoryService categoryService;
    private final BulletinMapper bulletinMapper;

    @Transactional
    public Bulletin createBulletin(BulletinRequest request, String userEmail) {
        User user = userService.findByEmail(userEmail);
        Category category = categoryService.getCategoryEntityById(request.getCategoryId());
        Bulletin bulletin = Bulletin.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .contacts(request.getContacts())
                .user(user)
                .category(category)
                .build();
        return bulletinRepository.save(bulletin);
    }

    @Transactional
    public Bulletin updateBulletin(Long id, BulletinRequest request, String userEmail) {
        Bulletin bulletin = findById(id);
        User user = userService.findByEmail(userEmail);
        if (!bulletin.getUser().getId().equals(user.getId()) && !user.getRole().equals(User.Role.ADMIN)) {
            throw new RuntimeException("You don't have permission to update this bulletin");
        }
        Category category = categoryService.getCategoryEntityById(request.getCategoryId());
        bulletin.setTitle(request.getTitle());
        bulletin.setDescription(request.getDescription());
        bulletin.setPrice(request.getPrice());
        bulletin.setContacts(request.getContacts());
        bulletin.setCategory(category);
        return bulletinRepository.save(bulletin);
    }

    @Transactional
    public void deleteBulletin(Long id, String userEmail) {
        Bulletin bulletin = findById(id);
        User user = userService.findByEmail(userEmail);
        if (!bulletin.getUser().getId().equals(user.getId()) && !user.getRole().equals(User.Role.ADMIN)) {
            throw new RuntimeException("You don't have permission to delete this bulletin");
        }
        bulletinRepository.delete(bulletin);
    }

    @Transactional(readOnly = true)
    public Bulletin findById(Long id) {
        Bulletin bulletin = bulletinRepository.findByIdWithDetails(id);
        if (bulletin == null) {
            throw new ResourceNotFoundException("Bulletin not found");
        }
        Hibernate.initialize(bulletin.getImages());
        Hibernate.initialize(bulletin.getComments());
        bulletin.setViews(bulletin.getViews() == null ? 1 : bulletin.getViews() + 1);
        bulletinRepository.save(bulletin);
        return bulletin;
    }

    @Transactional(readOnly = true)
    public Page<Bulletin> searchBulletins(Long categoryId, String searchTerm,
                                          Double minPrice, Double maxPrice, Pageable pageable) {
        List<Bulletin> bulletins = bulletinRepository.searchBulletinsData(
                categoryId, searchTerm, minPrice, maxPrice, pageable);
        bulletins.forEach(b -> {
            Hibernate.initialize(b.getUser());
            Hibernate.initialize(b.getCategory());
            Hibernate.initialize(b.getImages());
            Hibernate.initialize(b.getComments());
        });
        long total = bulletinRepository.countBulletins(categoryId, searchTerm, minPrice, maxPrice);
        return new PageImpl<>(bulletins, pageable, total);
    }

    @Transactional(readOnly = true)
    public Page<Bulletin> getUserBulletins(String userEmail, Pageable pageable) {
        User user = userService.findByEmail(userEmail);
        List<Bulletin> bulletins = bulletinRepository.findBulletinsByUser(user, pageable);
        bulletins.forEach(b -> {
            Hibernate.initialize(b.getUser());
            Hibernate.initialize(b.getCategory());
            Hibernate.initialize(b.getImages());
            Hibernate.initialize(b.getComments());
        });
        long total = bulletinRepository.countByUser(user);
        return new PageImpl<>(bulletins, pageable, total);
    }

    @Transactional(readOnly = true)
    public CursorResponse<BulletinResponse> searchBulletinsWithCursor(
            Long categoryId, String searchTerm, Double minPrice, Double maxPrice,
            CursorRequest cursorRequest) {
        int limit = Math.min(cursorRequest.getLimit(), 50);
        if (cursorRequest.getCursor() == null) {
            return getFirstPage(categoryId, searchTerm, minPrice, maxPrice, limit);
        }
        CursorUtil.CursorData cursorData = CursorUtil.decodeCursor(cursorRequest.getCursor());
        if (cursorData == null) {
            throw new IllegalArgumentException("Invalid cursor");
        }
        Pageable pageable = PageRequest.of(0, limit);
        List<Bulletin> items;
        boolean hasNext;
        boolean hasPrevious;
        String nextCursor = null;
        String previousCursor = null;
        if ("next".equals(cursorRequest.getDirection())) {
            items = bulletinRepository.findNextPage(
                    categoryId, searchTerm, minPrice, maxPrice,
                    cursorData.getDateTime(), cursorData.getId(), pageable);
            hasNext = items.size() == limit;
            hasPrevious = true;
            if (!items.isEmpty()) {
                Bulletin last = items.get(items.size() - 1);
                nextCursor = CursorUtil.encodeCursor(last.getCreatedAt(), last.getId());
                Bulletin first = items.get(0);
                previousCursor = CursorUtil.encodeCursor(first.getCreatedAt(), first.getId());
            }
        } else {
            items = bulletinRepository.findPreviousPage(
                    categoryId, searchTerm, minPrice, maxPrice,
                    cursorData.getDateTime(), cursorData.getId(), pageable);
            hasPrevious = items.size() == limit;
            hasNext = true;
            if (!items.isEmpty()) {
                Bulletin first = items.get(0);
                previousCursor = CursorUtil.encodeCursor(first.getCreatedAt(), first.getId());
                Bulletin last = items.get(items.size() - 1);
                nextCursor = CursorUtil.encodeCursor(last.getCreatedAt(), last.getId());
            }
        }
        items.forEach(b -> {
            Hibernate.initialize(b.getUser());
            Hibernate.initialize(b.getCategory());
            Hibernate.initialize(b.getImages());
            Hibernate.initialize(b.getComments());
        });
        long totalCount = bulletinRepository.countBulletins(categoryId, searchTerm, minPrice, maxPrice);
        List<BulletinResponse> responseItems = items.stream()
                .map(bulletinMapper::toResponse)
                .collect(Collectors.toList());
        return CursorResponse.<BulletinResponse>builder()
                .items(responseItems)
                .nextCursor(nextCursor)
                .previousCursor(previousCursor)
                .limit(limit)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .totalCount(totalCount)
                .build();
    }

    private CursorResponse<BulletinResponse> getFirstPage(
            Long categoryId, String searchTerm, Double minPrice, Double maxPrice, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Bulletin> items = bulletinRepository.findNextPage(
                categoryId, searchTerm, minPrice, maxPrice,
                LocalDateTime.now(), Long.MAX_VALUE, pageable);
        items.forEach(b -> {
            Hibernate.initialize(b.getUser());
            Hibernate.initialize(b.getCategory());
            Hibernate.initialize(b.getImages());
            Hibernate.initialize(b.getComments());
        });
        String nextCursor = null;
        if (!items.isEmpty()) {
            Bulletin last = items.get(items.size() - 1);
            nextCursor = CursorUtil.encodeCursor(last.getCreatedAt(), last.getId());
        }
        long totalCount = bulletinRepository.countBulletins(categoryId, searchTerm, minPrice, maxPrice);
        List<BulletinResponse> responseItems = items.stream()
                .map(bulletinMapper::toResponse)
                .collect(Collectors.toList());
        return CursorResponse.<BulletinResponse>builder()
                .items(responseItems)
                .nextCursor(nextCursor)
                .previousCursor(null)
                .limit(limit)
                .hasNext(items.size() == limit)
                .hasPrevious(false)
                .totalCount(totalCount)
                .build();
    }
}