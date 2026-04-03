package com.expensetracker.api.controllers;

import com.expensetracker.api.dtos.CategoryDto;
import com.expensetracker.api.dtos.CategorySummaryDto;
import com.expensetracker.api.dtos.MonthlySummaryDto;
import com.expensetracker.api.security.CustomUserDetails;
import com.expensetracker.api.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/")
public class SummaryController {
    private TransactionService transactionService;

    @Autowired
    public void setTransactionService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

//    @GetMapping("summary/income")
//    public ResponseEntity<List<CategorySummaryDto>> getIncomeSummary(@RequestParam int userId, @RequestParam int month, @RequestParam int year) {
//        return ResponseEntity.ok(transactionService.getIncomeSummary(userId, month, year));
//    }
    @GetMapping("summary/income")
    public ResponseEntity<List<CategorySummaryDto>> getIncomeSummary(Authentication authentication, @RequestParam int month, @RequestParam int year) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(transactionService.getIncomeSummary(user.getId(), month, year));
    }

    @GetMapping("summary/expense")
    public ResponseEntity<List<CategorySummaryDto>> getExpenseSummary(Authentication authentication, @RequestParam int month, @RequestParam int year) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(transactionService.getExpenseSummary(user.getId(), month, year));
    }

    @GetMapping("summary/monthly")
    public ResponseEntity<List<MonthlySummaryDto>> getMonthlySummary(Authentication authentication, @RequestParam int startMonth, @RequestParam int startYear, @RequestParam int endMonth, @RequestParam int endYear) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(transactionService.getMonthlySummary(user.getId(), startMonth, startYear, endMonth, endYear));
    }
}
