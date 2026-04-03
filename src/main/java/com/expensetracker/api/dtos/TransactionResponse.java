package com.expensetracker.api.dtos;

import lombok.Data;

import java.util.List;

@Data
public class TransactionResponse {
    private List<TransactionDto> contents;
    private int pageNo;
    private int pageSize;
    private long totalElements;
    private long totalPages;
    private boolean last;
}
