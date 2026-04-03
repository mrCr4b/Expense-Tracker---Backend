package com.expensetracker.api.dtos;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TransactionDto {
    private int id;
    private int userId;
    private int amount;
    private String description;
    private LocalDateTime date;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private CategoryDto categoryDto;
}
