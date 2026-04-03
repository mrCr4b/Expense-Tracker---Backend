package com.expensetracker.api.controllers;

import com.expensetracker.api.dtos.CategoryDto;
import com.expensetracker.api.dtos.CategoryResponse;
import com.expensetracker.api.dtos.TransactionResponse;
import com.expensetracker.api.models.Category;
import com.expensetracker.api.models.CategoryType;
import com.expensetracker.api.security.CustomUserDetails;
import com.expensetracker.api.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/")
public class CategoryController {
    private CategoryService categoryService;

    @Autowired
    public void setCategoryService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // cái này dùng cho việc lấy toàn bộ dữ liệu để hiển thị lên bảng
    @GetMapping("categories")
    public ResponseEntity<CategoryResponse> getCategories(
            @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
            Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(categoryService.getAllCategoriesByUserIdAndPage(pageNo, pageSize, user.getId()));
    }

//    @GetMapping("categories/{id}")
//    public ResponseEntity<List<CategoryDto>> getCategoryByUserId(@PathVariable int id) {
//        return ResponseEntity.ok(categoryService.getCategoriesByUserId(id));
//    }
    //cái này dùng cho việc lấy toàn bộ dữ liệu để hiển thị lên form chọn category khi tạo transaction
    @GetMapping("category")
    public ResponseEntity<List<CategoryDto>> getCategoryByUserId(Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(categoryService.getCategoriesByUserId(user.getId()));
    }

    @GetMapping("category/{id}")
    public ResponseEntity<CategoryDto> getCategoryById(@PathVariable int id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @PostMapping("category")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CategoryDto> createCategory(@RequestBody CategoryDto categoryDto, Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        categoryDto.setUserId(user.getId());

        return new ResponseEntity<>(categoryService.createCategory(categoryDto), HttpStatus.CREATED);
    }

    @PutMapping("category/{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable int id, @RequestBody CategoryDto categoryDto, Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        categoryDto.setUserId(user.getId());

        return new ResponseEntity<>(categoryService.updateCategory(id, categoryDto), HttpStatus.OK);
    }

    @DeleteMapping("category/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable int id) {
        categoryService.deleteCategory(id);

        return ResponseEntity.ok("deleted ok");
    }


    @GetMapping("categories/filter")
    public ResponseEntity<CategoryResponse> filterCategories(
            @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
            @RequestParam(value = "type", defaultValue = "category", required = false) String type,
            @RequestParam(value = "value", defaultValue = "category", required = false) String value,
            Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(categoryService.filterCategories(pageNo, pageSize, type, value, user.getId()));
    }

    @GetMapping("category/name")
    public ResponseEntity<List<String>> getCategoryNameByUserId(Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(categoryService.findNameByUserId(user.getId()));
    }
}
