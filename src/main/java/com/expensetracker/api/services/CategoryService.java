package com.expensetracker.api.services;

import com.expensetracker.api.dtos.CategoryDto;
import com.expensetracker.api.dtos.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryDto createCategory(CategoryDto categoryDto);

    CategoryResponse getAllCategoriesByUserIdAndPage(int pageNo, int pageSize, int userId);

    List<CategoryDto> getCategoriesByUserId(int userId);

    CategoryDto getCategoryById(int id);

    CategoryDto updateCategory(int id, CategoryDto categoryDto);

    void deleteCategory(int id);

    CategoryResponse filterCategories(int pageNo, int pageSize, String type, String value, int userId);

    List<String> findNameByUserId(int userId);
}
