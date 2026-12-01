package com.resolvehub.service;

import com.resolvehub.dto.request.CreateCategoryRequest;
import com.resolvehub.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> getAllCategories();
    List<CategoryResponse> getActiveCategories();
    CategoryResponse getCategoryById(Long id);
    CategoryResponse createCategory(CreateCategoryRequest request);
    CategoryResponse updateCategory(Long id, CreateCategoryRequest request);
    CategoryResponse toggleCategoryStatus(Long id);
}
