package com.bulletinboard.core.service;

import com.bulletinboard.core.dto.request.BulletinRequest;
import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.Category;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.exception.ResourceNotFoundException;
import com.bulletinboard.core.mapper.BulletinMapper;
import com.bulletinboard.core.repository.BulletinRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BulletinServiceTest {

    @Mock
    private BulletinRepository bulletinRepository;

    @Mock
    private UserService userService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private BulletinMapper bulletinMapper;

    @InjectMocks
    private BulletinService bulletinService;

    private User user;
    private User otherUser;
    private Category category;
    private Bulletin bulletin;
    private BulletinRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setRole(User.Role.USER);

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setEmail("other@example.com");
        otherUser.setRole(User.Role.USER);

        category = new Category();
        category.setId(1L);
        category.setName("Test Category");

        bulletin = Bulletin.builder()
                .id(1L)
                .title("Test Bulletin")
                .description("Test Description")
                .price(1000.0)
                .contacts("+79991234567")
                .user(user)
                .category(category)
                .views(0)
                .build();

        request = new BulletinRequest();
        request.setTitle("Test Bulletin");
        request.setDescription("Test Description");
        request.setPrice(1000.0);
        request.setContacts("+79991234567");
        request.setCategoryId(1L);
    }

    @Test
    void createBulletin_Success() {
        when(userService.findByEmail("test@example.com")).thenReturn(user);
        when(categoryService.getCategoryEntityById(1L)).thenReturn(category);
        when(bulletinRepository.save(any(Bulletin.class))).thenReturn(bulletin);

        Bulletin created = bulletinService.createBulletin(request, "test@example.com");

        assertThat(created).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Test Bulletin");
        assertThat(created.getUser()).isEqualTo(user);
        assertThat(created.getCategory()).isEqualTo(category);
        verify(bulletinRepository).save(any(Bulletin.class));
    }

    @Test
    void createBulletin_ShouldEncodeContacts() {
        when(userService.findByEmail("test@example.com")).thenReturn(user);
        when(categoryService.getCategoryEntityById(1L)).thenReturn(category);
        when(bulletinRepository.save(any(Bulletin.class))).thenReturn(bulletin);

        bulletinService.createBulletin(request, "test@example.com");

        verify(bulletinRepository).save(argThat(b ->
                b.getContacts().equals("+79991234567")
        ));
    }

    @Test
    void updateBulletin_ThrowsException_WhenUserNotOwnerAndNotAdmin() {
        when(bulletinRepository.findByIdWithDetails(1L)).thenReturn(bulletin);
        when(userService.findByEmail("other@example.com")).thenReturn(otherUser);

        assertThatThrownBy(() -> bulletinService.updateBulletin(1L, request, "other@example.com"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("don't have permission");
    }

    @Test
    void findById_Success() {
        when(bulletinRepository.findByIdWithDetails(1L)).thenReturn(bulletin);
        when(bulletinRepository.save(any(Bulletin.class))).thenReturn(bulletin);

        Bulletin found = bulletinService.findById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1L);
        assertThat(found.getViews()).isEqualTo(1);
        verify(bulletinRepository).save(any(Bulletin.class));
    }

    @Test
    void findById_ShouldIncrementViews() {
        Bulletin bulletinWithZeroViews = Bulletin.builder()
                .id(1L)
                .title("Test")
                .views(0)
                .build();

        when(bulletinRepository.findByIdWithDetails(1L)).thenReturn(bulletinWithZeroViews);
        when(bulletinRepository.save(any(Bulletin.class))).thenAnswer(inv -> inv.getArgument(0));

        Bulletin found = bulletinService.findById(1L);

        assertThat(found.getViews()).isEqualTo(1);
    }

    @Test
    void findById_ShouldHandleNullViews() {
        Bulletin bulletinWithNullViews = Bulletin.builder()
                .id(1L)
                .title("Test")
                .views(null)
                .build();

        when(bulletinRepository.findByIdWithDetails(1L)).thenReturn(bulletinWithNullViews);
        when(bulletinRepository.save(any(Bulletin.class))).thenAnswer(inv -> inv.getArgument(0));

        Bulletin found = bulletinService.findById(1L);

        assertThat(found.getViews()).isEqualTo(1);
    }

    @Test
    void findById_ThrowsException_WhenNotFound() {
        when(bulletinRepository.findByIdWithDetails(99L)).thenReturn(null);

        assertThatThrownBy(() -> bulletinService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Bulletin not found");
    }

    @Test
    void searchBulletins_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        when(bulletinRepository.searchBulletinsData(any(), any(), any(), any(), any()))
                .thenReturn(Collections.singletonList(bulletin));
        when(bulletinRepository.countBulletins(any(), any(), any(), any()))
                .thenReturn(1L);

        Page<Bulletin> result = bulletinService.searchBulletins(null, null, null, null, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(bulletinRepository).searchBulletinsData(any(), any(), any(), any(), any());
        verify(bulletinRepository).countBulletins(any(), any(), any(), any());
    }

    @Test
    void searchBulletins_WithFilters_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        when(bulletinRepository.searchBulletinsData(eq(1L), eq("test"), eq(100.0), eq(1000.0), any()))
                .thenReturn(Collections.singletonList(bulletin));
        when(bulletinRepository.countBulletins(eq(1L), eq("test"), eq(100.0), eq(1000.0)))
                .thenReturn(1L);

        Page<Bulletin> result = bulletinService.searchBulletins(1L, "test", 100.0, 1000.0, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void searchBulletins_ReturnsEmptyPage_WhenNoResults() {
        Pageable pageable = PageRequest.of(0, 10);
        when(bulletinRepository.searchBulletinsData(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(bulletinRepository.countBulletins(any(), any(), any(), any()))
                .thenReturn(0L);

        Page<Bulletin> result = bulletinService.searchBulletins(null, null, null, null, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void getUserBulletins_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userService.findByEmail("test@example.com")).thenReturn(user);
        when(bulletinRepository.findBulletinsByUser(eq(user), any(Pageable.class)))
                .thenReturn(Collections.singletonList(bulletin));
        when(bulletinRepository.countByUser(user)).thenReturn(1L);

        Page<Bulletin> result = bulletinService.getUserBulletins("test@example.com", pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(bulletinRepository).findBulletinsByUser(eq(user), any(Pageable.class));
        verify(bulletinRepository).countByUser(user);
    }

    @Test
    void getUserBulletins_ReturnsEmptyPage_WhenNoBulletins() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userService.findByEmail("test@example.com")).thenReturn(user);
        when(bulletinRepository.findBulletinsByUser(eq(user), any(Pageable.class)))
                .thenReturn(Collections.emptyList());
        when(bulletinRepository.countByUser(user)).thenReturn(0L);

        Page<Bulletin> result = bulletinService.getUserBulletins("test@example.com", pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.getContent()).isEmpty();
    }
}