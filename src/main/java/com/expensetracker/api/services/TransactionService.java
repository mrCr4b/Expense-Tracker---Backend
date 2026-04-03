package com.expensetracker.api.services;

import com.expensetracker.api.dtos.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionService {
//    TransactionDto createTransaction(int categoryId, TransactionDto transactionDto);
    TransactionDto createTransaction(TransactionDto transactionDto);

    List<TransactionDto> findByCategoryId(int categoryId);

    List<TransactionDto> findByUserId(int userId);

    List<String> findDescriptionByUserId(int userId);

    TransactionDto findTransactionById(int id);

    TransactionDto updateTransaction(int id, TransactionDto transactionDto);

    void deleteTransactionById(int id);

    List<CategorySummaryDto> getIncomeSummary(int userId, int month, int year);

    List<CategorySummaryDto> getExpenseSummary(int userId, int month, int year);

    List<MonthlySummaryDto>  getMonthlySummary(int userId, int startMonth, int startYear, int endMonth, int endYear);

    TransactionResponse getAllTransactionsByUserIdAndPage(int pageNo, int pageSize, int userId);

    TransactionResponse filterTransactions(int pageNo, int pageSize, String type, String value, int userId);

    public List<MonthlyNetDto> getMonthlyNet(int userId, LocalDateTime start, LocalDateTime end);
}
