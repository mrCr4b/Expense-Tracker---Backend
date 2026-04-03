package com.expensetracker.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthlySummaryDto {
    private int year;
    private int month;
    private Long income;
    private Long expense;
}
