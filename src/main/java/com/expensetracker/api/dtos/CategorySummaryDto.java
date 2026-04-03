package com.expensetracker.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategorySummaryDto {
    private int categoryId;
    private String categoryName;
    private Long amount;
}
