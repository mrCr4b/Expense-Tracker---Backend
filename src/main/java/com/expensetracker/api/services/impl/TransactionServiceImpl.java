package com.expensetracker.api.services.impl;

import com.expensetracker.api.dtos.*;
import com.expensetracker.api.exceptions.CategoryNotFoundException;
import com.expensetracker.api.models.Category;
import com.expensetracker.api.models.CategoryType;
import com.expensetracker.api.models.Transaction;
import com.expensetracker.api.models.UserInfo;
import com.expensetracker.api.repositories.CategoryRepository;
import com.expensetracker.api.repositories.TransactionRepository;
import com.expensetracker.api.repositories.UserInfoRepository;
import com.expensetracker.api.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionServiceImpl implements TransactionService {
    private CategoryRepository categoryRepository;
    private TransactionRepository transactionRepository;
    private UserInfoRepository userInfoRepository;

    @Autowired
    public TransactionServiceImpl(TransactionRepository transactionRepository, CategoryRepository categoryRepository, UserInfoRepository userInfoRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userInfoRepository = userInfoRepository;
    }

//    @Override
//    public TransactionDto createTransaction(int categoryId, TransactionDto transactionDto) {
//        Transaction transaction = mapToEntity(transactionDto);
//
//        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new CategoryNotFoundException("Category not found xxx"));
//
//        transaction.setCategory(category);
//
//        Transaction savedTransaction = transactionRepository.save(transaction);
//
//        return mapToDto(savedTransaction);
//    }
    @Override
    public TransactionDto createTransaction(TransactionDto transactionDto) {
//            Transaction transaction = mapToEntity(transactionDto);
//
//            Category category = categoryRepository.findById(transactionDto.getCategoryDto().getId()).orElseThrow(() -> new CategoryNotFoundException("Category not found xxx"));
//
//            transaction.setCategory(category);
//
//            Transaction savedTransaction = transactionRepository.save(transaction);
//
//            return mapToDto(savedTransaction);
        Transaction transaction = mapToEntity(transactionDto);

        Category category = categoryRepository.findById(transactionDto.getCategoryDto().getId()).orElseThrow(() -> new CategoryNotFoundException("Category not found xxx"));

        UserInfo userInfo = userInfoRepository.findById(transactionDto.getUserId()).orElseThrow(() -> new RuntimeException("User Info not found"));

//        if (category.getCategoryType() == CategoryType.INCOME) {
//            userInfo.setWallet(userInfo.getWallet() + transaction.getAmount());
//        }
//        else {
//            userInfo.setWallet(userInfo.getWallet() - transaction.getAmount());
//        }

        applyTransactionEffect(userInfo, category.getCategoryType(), transaction.getAmount());

        userInfoRepository.save(userInfo);

        transaction.setCategory(category);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return mapToDto(savedTransaction);
    }

    @Override
    public List<TransactionDto> findByCategoryId(int categoryId) {
        List<Transaction> transactions = transactionRepository.findByCategory_Id(categoryId);

        return transactions.stream().map(t -> mapToDto(t)).collect(Collectors.toList());
    }

    @Override
    public List<TransactionDto> findByUserId(int userId) {
        List<Transaction> transactions = transactionRepository.findAllByUserId(userId);

        return transactions.stream().map(t -> mapToDto(t)).collect(Collectors.toList());
    }

    @Override
    public List<String> findDescriptionByUserId(int userId) {
        return transactionRepository.findDistinctDescriptionsByUserId(userId);
    }

    @Override
    public TransactionDto findTransactionById(int id) {
        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));

        return mapToDto(transaction);
    }

    @Override
    public TransactionDto updateTransaction(int id, TransactionDto transactionDto) {
//        Transaction transaction = transactionRepository.findById(id).orElse(null);
//        if (transaction != null) {
//            transaction.setDescription(transactionDto.getDescription());
//            transaction.setAmount(transactionDto.getAmount());
//            transaction.setUpdatedAt(LocalDateTime.now());
//
//            Transaction savedTransaction = transactionRepository.save(transaction);
//            return mapToDto(savedTransaction);
//        }
//        return null;
        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
        int oldAmount = transaction.getAmount();
        int newAmount = transactionDto.getAmount();
        Category newCategory = categoryRepository.findById(transactionDto.getCategoryDto().getId()).orElseThrow(() -> new CategoryNotFoundException("Category not found xxx"));
        UserInfo userInfo = userInfoRepository.findById(transactionDto.getUserId()).orElseThrow(() -> new RuntimeException("User Info not found"));
//        int wallet = userInfo.getWallet();

        // revert old transaction
//        if (transaction.getCategory().getCategoryType() == CategoryType.INCOME) {
//            wallet -= oldAmount;
//        }
//        else {
//            wallet += oldAmount;
//        }
        revertTransactionEffect(userInfo, transaction.getCategory().getCategoryType(), oldAmount);

        // apply new transaction
//        if (newCategory.getCategoryType() == CategoryType.INCOME) {
//            wallet += newAmount;
//        }
//        else {
//            wallet -= newAmount;
//        }
        applyTransactionEffect(userInfo, newCategory.getCategoryType(), newAmount);

//        userInfo.setWallet(wallet);

        userInfoRepository.save(userInfo);

        transaction.setDescription(transactionDto.getDescription());
        transaction.setDate(transactionDto.getDate());
        transaction.setAmount(transactionDto.getAmount());
        transaction.setUpdatedAt(LocalDateTime.now());
        transaction.setCategory(newCategory);

        Transaction savedTransaction = transactionRepository.save(transaction);
        return mapToDto(savedTransaction);
    }

    @Override
    @Transactional
    public void deleteTransactionById(int id) {
//        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
//        if (transaction != null) {
//            transactionRepository.delete(transaction);
//        }

        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
        int oldAmount = transaction.getAmount();

        UserInfo userInfo = userInfoRepository.findById(transaction.getUserId()).orElseThrow(() -> new RuntimeException("User Info not found"));
//        int wallet = userInfo.getWallet();

        // revert old transaction
//        if (transaction.getCategory().getCategoryType() == CategoryType.INCOME) {
//            wallet -= oldAmount;
//        }
//        else {
//            wallet += oldAmount;
//        }
        revertTransactionEffect(userInfo, transaction.getCategory().getCategoryType(), oldAmount);

//        userInfo.setWallet(wallet);

        userInfoRepository.save(userInfo);

        transactionRepository.delete(transaction);
    }

    @Override
    public List<CategorySummaryDto> getIncomeSummary(int userId, int month, int year) {
        return transactionRepository.getIncomeSummaryByMonthAndYear(userId, month, year);
    }

    @Override
    public List<CategorySummaryDto> getExpenseSummary(int userId, int month, int year) {
        return transactionRepository.getExpenseSummaryByMonthAndYear(userId, month, year);
    }

    @Override
    public List<MonthlySummaryDto> getMonthlySummary(int userId, int startMonth, int startYear, int endMonth, int endYear) {
        return transactionRepository.getMonthlySummary(userId, startMonth, startYear, endMonth, endYear);
    }

    @Override
    public TransactionResponse getAllTransactionsByUserIdAndPage(int pageNo, int pageSize, int userId) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("date").descending());
        Page<Transaction> transactions = transactionRepository.findAllByUserId(userId, pageable);
        List<Transaction> transactionList = transactions.getContent();
        List<TransactionDto> contents = transactionList.stream().map(this::mapToDto).collect(Collectors.toList());

        TransactionResponse response = new TransactionResponse();
        response.setContents(contents);
        response.setPageNo(transactions.getNumber());
        response.setPageSize(transactions.getSize());
        response.setTotalElements(transactions.getTotalElements());
        response.setTotalPages(transactions.getTotalPages());
        response.setLast(transactions.isLast());

        return response;
    }

    @Override
    public TransactionResponse filterTransactions(int pageNo, int pageSize, String type, String value, int userId) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by("date").descending());

        Page<Transaction> transactions;

        switch (type) {
            case "description":
                transactions = transactionRepository
                        .findAllByUserIdAndDescriptionContainingIgnoreCase(userId, value, pageable);
                break;

            case "category":
                transactions = transactionRepository
                        .findAllByUserIdAndCategory_Name(userId, value, pageable);
                break;

            case "type":
                transactions = transactionRepository
                        .findAllByUserIdAndCategory_CategoryType(
                                userId,
                                CategoryType.valueOf(value), // INCOME / EXPENSE
                                pageable
                        );
                break;

            default: // "all"
                transactions = transactionRepository
                        .findAllByUserId(userId, pageable);
        }

        List<TransactionDto> contents = transactions.getContent()
                .stream()
                .map(this::mapToDto)
                .toList();

        TransactionResponse response = new TransactionResponse();
        response.setContents(contents);
        response.setPageNo(transactions.getNumber());
        response.setPageSize(transactions.getSize());
        response.setTotalElements(transactions.getTotalElements());
        response.setTotalPages(transactions.getTotalPages());
        response.setLast(transactions.isLast());

        return response;
    }

    @Override
    public List<MonthlyNetDto> getMonthlyNet(int userId, LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = transactionRepository.getMonthlySummary(userId, start, end);

        List<MonthlyNetDto> result = new ArrayList<>();

        for (Object[] row : rows) {
            int year = (int) row[0];
            int month = (int) row[1];
            double income = ((Number) row[2]).doubleValue();
            double expense = ((Number) row[3]).doubleValue();

            double net = income - expense;

            result.add(new MonthlyNetDto(year, month, income, expense, net));
        }

        return result;
    }

    private Transaction mapToEntity(TransactionDto transactionDto) {
        Transaction transaction = new Transaction();
        transaction.setUserId(transactionDto.getUserId());
        transaction.setAmount(transactionDto.getAmount());
        transaction.setDescription(transactionDto.getDescription());
        transaction.setDate(transactionDto.getDate());
        transaction.setCreatedAt(transactionDto.getCreatedAt());
        transaction.setUpdatedAt(transactionDto.getUpdatedAt());

        return transaction;
    }
    private TransactionDto mapToDto(Transaction transaction) {
        TransactionDto transactionDto = new TransactionDto();
        transactionDto.setId(transaction.getId());
        transactionDto.setUserId(transaction.getUserId());
        transactionDto.setAmount(transaction.getAmount());
        transactionDto.setDescription(transaction.getDescription());
        transactionDto.setDate(transaction.getDate());
        transactionDto.setCreatedAt(transaction.getCreatedAt());
        transactionDto.setUpdatedAt(transaction.getUpdatedAt());
        Category category = transaction.getCategory();
        if (category != null) {
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setId(category.getId());
            categoryDto.setName(category.getName());
            categoryDto.setCategoryType(category.getCategoryType());

            transactionDto.setCategoryDto(categoryDto);
        }

        return transactionDto;
    }

    private void applyTransactionEffect(UserInfo userInfo, CategoryType type, int amount) {

        if (type == CategoryType.INCOME) {
            userInfo.setWallet(userInfo.getWallet() + amount);
        } else {
            userInfo.setWallet(userInfo.getWallet() - amount);
        }

    }

    private void revertTransactionEffect(UserInfo userInfo, CategoryType type, int amount) {

        if (type == CategoryType.INCOME) {
            userInfo.setWallet(userInfo.getWallet() - amount);
        } else {
            userInfo.setWallet(userInfo.getWallet() + amount);
        }

    }

}
