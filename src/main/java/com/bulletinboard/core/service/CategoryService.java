package com.bulletinboard.core.service;

import com.bulletinboard.core.dto.response.CategoryResponse;
import com.bulletinboard.core.entity.Category;
import com.bulletinboard.core.exception.ResourceNotFoundException;
import com.bulletinboard.core.mapper.CategoryMapper;
import com.bulletinboard.core.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public Category getCategoryEntityById(Long id) {
        log.info("Загрузка сущности категории {} из БД", id);
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    @Cacheable(value = "categories", key = "'all'")
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        log.info("Загрузка категорий из БД (не из кэша)");
        List<Category> categories = categoryRepository.findByParentIsNull();
        return categories.stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "categories", key = "#id")
    public CategoryResponse findById(Long id) {
        log.info("Загрузка категории {} из БД (не из кэша)", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return categoryMapper.toResponse(category);
    }

    @Cacheable(value = "categories", key = "'sub_' + #parentId")
    public List<CategoryResponse> getSubcategories(Long parentId) {
        log.info("Загрузка подкатегорий для {} из БД (не из кэша)", parentId);
        Category parent = categoryRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));
        return categoryRepository.findByParent(parent).stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = "categories", allEntries = true)
    public void refreshCategories() {
        log.info("Кэш категорий очищен");
    }
}