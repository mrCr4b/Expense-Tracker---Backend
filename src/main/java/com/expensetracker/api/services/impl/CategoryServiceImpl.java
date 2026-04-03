package com.expensetracker.api.services.impl;

import com.expensetracker.api.dtos.CategoryDto;
import com.expensetracker.api.dtos.CategoryResponse;
import com.expensetracker.api.dtos.TransactionDto;
import com.expensetracker.api.dtos.TransactionResponse;
import com.expensetracker.api.exceptions.CategoryNotFoundException;
import com.expensetracker.api.models.Category;
import com.expensetracker.api.models.CategoryType;
import com.expensetracker.api.models.Transaction;
import com.expensetracker.api.repositories.CategoryRepository;
import com.expensetracker.api.repositories.TransactionRepository;
import com.expensetracker.api.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {
    private CategoryRepository categoryRepository;
    private TransactionRepository transactionRepository;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository, TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
//        Category category = new Category();
//        category.setId(categoryDto.getId());
//        category.setUserId(categoryDto.getUserId());
//        category.setName(categoryDto.getName());
//        category.setCategoryType(categoryDto.getCategoryType());
        Category category = mapToEntity(categoryDto);
        if (categoryRepository.existsByUserIdAndNameIgnoreCaseAndCategoryType(
                category.getUserId(),
                category.getName(),
                category.getCategoryType()
        )) {
            throw new RuntimeException("Category đã tồn tại");
        }

        Category savedCategory = categoryRepository.save(category);

//        CategoryDto response  = new CategoryDto();
//        response.setId(savedCategory.getId());
//        response.setUserId(savedCategory.getUserId());
//        response.setName(savedCategory.getName());
//        response.setCategoryType(savedCategory.getCategoryType());

        return mapToDto(savedCategory);

    }

    @Override
    public CategoryResponse getAllCategoriesByUserIdAndPage(int pageNo, int pageSize, int userId) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);

//        Page<Category> categories = categoryRepository.findAll(pageable);
        Page<Category> categories = categoryRepository.findAllByUserId(userId, pageable);
        List<Category> categoryList = categories.getContent();
        List<CategoryDto> contents = categoryList.stream().map(c -> mapToDto(c)).collect(Collectors.toList());

        CategoryResponse response = new CategoryResponse();
        response.setContents(contents);
        response.setPageNo(categories.getNumber());
        response.setPageSize(categories.getSize());
        response.setTotalElements(categories.getTotalElements());
        response.setTotalPages(categories.getTotalPages());
        response.setLast(categories.isLast());

        return response;
    }

    @Override
    public List<CategoryDto> getCategoriesByUserId(int userId) {
        List<Category> categories = categoryRepository.findAllByUserId(userId);

        return categories.stream().map(t -> mapToDto(t)).collect(Collectors.toList());
    }

    @Override
    public CategoryDto getCategoryById(int id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException("Category not found xxx"));

        return mapToDto(category);
    }

    @Override
    public CategoryDto updateCategory(int id, CategoryDto categoryDto) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException("Category not found xxx"));
        category.setUserId(categoryDto.getUserId());
        category.setName(categoryDto.getName());
        category.setCategoryType(categoryDto.getCategoryType());

        Category savedCategory = categoryRepository.save(category);

        return mapToDto(savedCategory);
    }

    @Override
    public void deleteCategory(int id) {
        if (!transactionRepository.findByCategory_Id(id).isEmpty()) {
            throw new RuntimeException("Cannot delete category with transactions");
        }

        categoryRepository.deleteById(id);
    }

    @Override
    public CategoryResponse filterCategories(int pageNo, int pageSize, String type, String value, int userId) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("id").descending());

        Page<Category> categories;
        switch (type) {
            case "name":
                categories = categoryRepository
                        .findAllByUserIdAndName(userId, value, pageable);
                break;

            case "type":
                categories = categoryRepository
                        .findAllByUserIdAndCategoryType(
                                userId,
                                CategoryType.valueOf(value), // INCOME / EXPENSE
                                pageable
                        );
                break;

            default: // "all"
                categories = categoryRepository.findAllByUserId(userId, pageable);
        }

        List<CategoryDto> contents = categories.getContent()
                .stream()
                .map(this::mapToDto)
                .toList();

        CategoryResponse response = new CategoryResponse();
        response.setContents(contents);
        response.setPageNo(categories.getNumber());
        response.setPageSize(categories.getSize());
        response.setTotalElements(categories.getTotalElements());
        response.setTotalPages(categories.getTotalPages());
        response.setLast(categories.isLast());

        return response;
    }

    @Override
    public List<String> findNameByUserId(int userId) {
        return categoryRepository.findDistinctNameByUserId(userId);
    }

    public CategoryDto mapToDto(Category category) {
        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setId(category.getId());
        categoryDto.setUserId(category.getUserId());
        categoryDto.setName(category.getName());
        categoryDto.setCategoryType(category.getCategoryType());

        return categoryDto;
    }

    public Category mapToEntity(CategoryDto categoryDto) {
        Category category = new Category();
        category.setId(categoryDto.getId());
        category.setUserId(categoryDto.getUserId());
        category.setName(categoryDto.getName());
        category.setCategoryType(categoryDto.getCategoryType());

        return category;
    }
}
