package com.bulletinboard.core.controller;

import com.bulletinboard.core.dto.request.BulletinRequest;
import com.bulletinboard.core.dto.request.CursorRequest;
import com.bulletinboard.core.dto.response.BulletinResponse;
import com.bulletinboard.core.dto.response.CursorResponse;
import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.mapper.BulletinMapper;
import com.bulletinboard.core.service.BulletinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/bulletins")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Объявления", description = "Управление объявлениями")
public class BulletinController {

    private final BulletinService bulletinService;
    private final BulletinMapper bulletinMapper;

    @GetMapping("/public")
    @Operation(summary = "Получить все объявления (обычная пагинация)",
            description = "Публичный доступ с фильтрацией и пагинацией. Использует offset/limit пагинацию.")
    public ResponseEntity<Page<BulletinResponse>> getAllBulletins(
            @Parameter(description = "ID категории для фильтрации")
            @RequestParam(required = false) Long categoryId,

            @Parameter(description = "Поисковый запрос (по заголовку и описанию)")
            @RequestParam(required = false) String search,

            @Parameter(description = "Минимальная цена")
            @RequestParam(required = false) Double minPrice,

            @Parameter(description = "Максимальная цена")
            @RequestParam(required = false) Double maxPrice,

            @Parameter(description = "Параметры пагинации и сортировки")
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Bulletin> bulletins = bulletinService.searchBulletins(
                categoryId, search, minPrice, maxPrice, pageable);

        Page<BulletinResponse> response = bulletins.map(bulletinMapper::toResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/public/{id}")
    @Operation(summary = "Получить объявление по ID",
            description = "Публичный доступ к конкретному объявлению")
    public ResponseEntity<BulletinResponse> getBulletinById(
            @Parameter(description = "ID объявления", required = true, example = "1")
            @PathVariable Long id) {

        Bulletin bulletin = bulletinService.findById(id);
        return ResponseEntity.ok(bulletinMapper.toResponse(bulletin));
    }

    @GetMapping("/cursor")
    @Operation(summary = "Поиск объявлений (курсорная пагинация)",
            description = "Использует курсорную пагинацию для бесконечной прокрутки. " +
                    "Для первой страницы не передавайте cursor, для следующих используйте nextCursor из ответа.")
    public ResponseEntity<CursorResponse<BulletinResponse>> searchWithCursor(
            @Parameter(description = "ID категории для фильтрации")
            @RequestParam(required = false) Long categoryId,

            @Parameter(description = "Поисковый запрос (по заголовку и описанию)")
            @RequestParam(required = false) String search,

            @Parameter(description = "Минимальная цена")
            @RequestParam(required = false) Double minPrice,

            @Parameter(description = "Максимальная цена")
            @RequestParam(required = false) Double maxPrice,

            @Parameter(description = "Курсор для пагинации (получить из предыдущего ответа)")
            @RequestParam(required = false) String cursor,

            @Parameter(description = "Количество элементов на странице (макс 50)")
            @RequestParam(defaultValue = "20") int limit,

            @Parameter(description = "Направление: next (дальше) или previous (назад)")
            @RequestParam(defaultValue = "next") String direction) {

        CursorRequest cursorRequest = new CursorRequest();
        cursorRequest.setCursor(cursor);
        cursorRequest.setLimit(limit);
        cursorRequest.setDirection(direction);

        CursorResponse<BulletinResponse> result = bulletinService.searchBulletinsWithCursor(
                categoryId, search, minPrice, maxPrice, cursorRequest);

        return ResponseEntity.ok(result);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Создать объявление",
            description = "Только для авторизованных пользователей")
    public ResponseEntity<BulletinResponse> createBulletin(
            @Parameter(description = "Данные объявления", required = true)
            @Valid @RequestBody BulletinRequest request,

            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        Bulletin bulletin = bulletinService.createBulletin(request, userDetails.getUsername());
        return ResponseEntity.ok(bulletinMapper.toResponse(bulletin));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Обновить объявление",
            description = "Только для автора объявления или администратора")
    public ResponseEntity<BulletinResponse> updateBulletin(
            @Parameter(description = "ID объявления", required = true, example = "1")
            @PathVariable Long id,

            @Parameter(description = "Обновленные данные объявления", required = true)
            @Valid @RequestBody BulletinRequest request,

            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        Bulletin bulletin = bulletinService.updateBulletin(id, request, userDetails.getUsername());
        return ResponseEntity.ok(bulletinMapper.toResponse(bulletin));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Удалить объявление",
            description = "Только для автора объявления или администратора")
    public ResponseEntity<?> deleteBulletin(
            @Parameter(description = "ID объявления", required = true, example = "1")
            @PathVariable Long id,

            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        bulletinService.deleteBulletin(id, userDetails.getUsername());
        return ResponseEntity.ok("Bulletin deleted successfully");
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Мои объявления",
            description = "Получить объявления текущего пользователя")
    public ResponseEntity<Page<BulletinResponse>> getMyBulletins(
            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails,

            @Parameter(description = "Параметры пагинации и сортировки")
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<Bulletin> bulletins = bulletinService.getUserBulletins(userDetails.getUsername(), pageable);
        Page<BulletinResponse> response = bulletins.map(bulletinMapper::toResponse);
        return ResponseEntity.ok(response);
    }
}