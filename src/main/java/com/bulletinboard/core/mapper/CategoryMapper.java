package com.bulletinboard.core.mapper;

import com.bulletinboard.core.dto.response.CategoryResponse;
import com.bulletinboard.core.entity.Category;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        if (category == null) return null;

        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setLevel(category.getLevel());

        if (category.getParent() != null) {
            response.setParentId(category.getParent().getId());
        }

        if (category.getSubcategories() != null) {
            response.setSubcategories(
                    category.getSubcategories().stream()
                            .map(this::toResponse)
                            .collect(Collectors.toList())
            );
        }

        return response;
    }
}