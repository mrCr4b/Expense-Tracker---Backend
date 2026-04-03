package com.expensetracker.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MonthlyNetDto {
    private int year;
    private int month;
    private double income;
    private double expense;
    private double net;
}
