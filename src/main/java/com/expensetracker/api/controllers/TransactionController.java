package com.expensetracker.api.controllers;

import com.expensetracker.api.dtos.TransactionDto;
import com.expensetracker.api.dtos.TransactionResponse;
import com.expensetracker.api.security.CustomUserDetails;
import com.expensetracker.api.security.CustomUserDetailsService;
import com.expensetracker.api.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/")
public class TransactionController {
    private TransactionService transactionService;

    @Autowired
    public void setTransactionService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

//    @PostMapping("categories/{id}/transactions")
//    @ResponseStatus(HttpStatus.CREATED)
//    public ResponseEntity<TransactionDto> createTransaction(@PathVariable int id, @RequestBody TransactionDto transactionDto) {
//        transactionDto.setCreatedAt(LocalDateTime.now());
//
//        return new ResponseEntity<>(transactionService.createTransaction(id, transactionDto), HttpStatus.CREATED);
//    }

    @GetMapping("category/{id}/transaction")
    public ResponseEntity<List<TransactionDto>> getTransactionsByCategory(@PathVariable int id) {

        return ResponseEntity.ok(transactionService.findByCategoryId(id));
    }



    @GetMapping("transaction/{id}")
    public ResponseEntity<TransactionDto> getTransactionById(@PathVariable int id) {

        return ResponseEntity.ok(transactionService.findTransactionById(id));
    }

//    @GetMapping("transactions/{userId}")
//    public ResponseEntity<List<TransactionDto>> getTransactionByUserId(@PathVariable int userId) {
//
//        return ResponseEntity.ok(transactionService.findByUserId(userId));
//    }
// cái này dùng cho việc lấy toàn bộ dữ liệu để hiển thị lên bảng
    @GetMapping("transactions")
    public ResponseEntity<TransactionResponse> getTransactions(
            @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
            Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();


        return ResponseEntity.ok(transactionService.getAllTransactionsByUserIdAndPage(pageNo, pageSize, user.getId()));
    }

    @GetMapping("transactions/filter")
    public ResponseEntity<TransactionResponse> filterTransactions(
            @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
            @RequestParam(value = "type", defaultValue = "category", required = false) String type,
            @RequestParam(value = "value", defaultValue = "category", required = false) String value,
            Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();


        return ResponseEntity.ok(transactionService.filterTransactions(pageNo, pageSize, type, value, user.getId()));
    }

    @GetMapping("transaction/description")
    public ResponseEntity<List<String>> getTransactionDescriptionByUserId(Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(transactionService.findDescriptionByUserId(user.getId()));
    }

    @GetMapping("transaction")
    public ResponseEntity<List<TransactionDto>> getTransactionByUserId(Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(transactionService.findByUserId(user.getId()));
    }

    @PostMapping("transaction")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<TransactionDto> createTransaction(@RequestBody TransactionDto transactionDto, Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        transactionDto.setUserId(user.getId());
        transactionDto.setCreatedAt(LocalDateTime.now());

        return new ResponseEntity<>(transactionService.createTransaction(transactionDto), HttpStatus.CREATED);
    }

    @PutMapping("transaction/{id}")
    public ResponseEntity<TransactionDto> updateTransaction(@PathVariable int id, @RequestBody TransactionDto transactionDto, Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        transactionDto.setUserId(user.getId());

        return ResponseEntity.ok(transactionService.updateTransaction(id, transactionDto));
    }

    @DeleteMapping("transaction/{id}")
    public ResponseEntity<String> deleteTransactionById(@PathVariable int id) {
        transactionService.deleteTransactionById(id);

        return ResponseEntity.ok("deleted ok");
    }

    @GetMapping("/stats/monthly-net")
    public ResponseEntity<?> getMonthlyNet(
            Authentication authentication,
            @RequestParam String start,
            @RequestParam String end
    ) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        LocalDateTime startDate = LocalDate.parse(start).atStartOfDay();
        LocalDateTime endDate = LocalDate.parse(end).atTime(23, 59, 59);

        return ResponseEntity.ok(
                transactionService.getMonthlyNet(user.getId(), startDate, endDate)
        );
    }
}
