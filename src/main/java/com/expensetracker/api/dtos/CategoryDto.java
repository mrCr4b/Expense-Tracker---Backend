package com.expensetracker.api.dtos;

import com.expensetracker.api.models.CategoryType;
import lombok.Data;

@Data
public class CategoryDto {
    private int id;
    private int userId;
    private String name;
    private CategoryType categoryType;
}
