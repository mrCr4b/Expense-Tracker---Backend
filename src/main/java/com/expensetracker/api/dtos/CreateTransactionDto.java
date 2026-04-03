package com.expensetracker.api.dtos;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CreateTransactionDto {
    private int userId;
    private int amount;
    private String description;
    private LocalDate date;
    private LocalDateTime createdAt;

    private int categoryId;
}
