package com.quickserve.service;

import com.quickserve.dto.CategoryDto;
import java.util.List;

public interface CategoryService {
    List<CategoryDto> getAllActiveCategories();
    CategoryDto getCategoryById(Long id);
    CategoryDto createCategory(CategoryDto categoryDto);
}
