package com.bulletinboard.core.controller;

import com.bulletinboard.core.dto.response.CategoryResponse;
import com.bulletinboard.core.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
@Tag(name = "Категории", description = "Управление категориями объявлений")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Получить все категории")
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить категорию по ID")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.findById(id));
    }

    @GetMapping("/{id}/subcategories")
    @Operation(summary = "Получить подкатегории")
    public ResponseEntity<List<CategoryResponse>> getSubcategories(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getSubcategories(id));
    }

    @PostMapping("/admin/refresh-cache")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Очистить кэш категорий ADMIN")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<String> refreshCategoryCache() {
        log.info("Админ запросил очистку кэша категорий");

        try {
            categoryService.refreshCategories();
            return ResponseEntity.ok("Кэш категорий успешно очищен");
        } catch (Exception e) {
            log.error("Ошибка при очистке кэша: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Ошибка при очистке кэша: " + e.getMessage());
        }
    }
}