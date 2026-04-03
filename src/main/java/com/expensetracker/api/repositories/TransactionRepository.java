package com.expensetracker.api.repositories;

import com.expensetracker.api.dtos.CategorySummaryDto;
import com.expensetracker.api.dtos.MonthlySummaryDto;
import com.expensetracker.api.models.Category;
import com.expensetracker.api.models.CategoryType;
import com.expensetracker.api.models.Transaction;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    List<Transaction> findByCategory_Id(int categoryId);

    List<Transaction> findAllByUserId(int userId);

    @Query("""
        SELECT new com.expensetracker.api.dtos.CategorySummaryDto(
            c.id,
            c.name,
            SUM(t.amount)
        )
        FROM Transaction t
        JOIN t.category c
        WHERE t.userId = :userId
          AND c.categoryType = com.expensetracker.api.models.CategoryType.INCOME
          AND MONTH(t.date) = :month
          AND YEAR(t.date) = :year
        GROUP BY c.id, c.name
    """)
    List<CategorySummaryDto> getIncomeSummaryByMonthAndYear(
            @Param("userId") int userId,
            @Param("month") int month,
            @Param("year") int year
    );

    @Query("""
        SELECT new com.expensetracker.api.dtos.CategorySummaryDto(
            c.id,
            c.name,
            SUM(t.amount)
        )
        FROM Transaction t
        JOIN t.category c
        WHERE t.userId = :userId
          AND c.categoryType = com.expensetracker.api.models.CategoryType.EXPENSE
          AND MONTH(t.date) = :month
          AND YEAR(t.date) = :year
        GROUP BY c.id, c.name
    """)
    List<CategorySummaryDto> getExpenseSummaryByMonthAndYear(
            @Param("userId") int userId,
            @Param("month") int month,
            @Param("year") int year
    );

    @Query("""
        SELECT new com.expensetracker.api.dtos.MonthlySummaryDto(
            YEAR(t.date),
            MONTH(t.date),
            SUM(CASE WHEN c.categoryType = com.expensetracker.api.models.CategoryType.INCOME THEN t.amount ELSE 0 END),
            SUM(CASE WHEN c.categoryType = com.expensetracker.api.models.CategoryType.EXPENSE THEN t.amount ELSE 0 END)
        )
        FROM Transaction t
        JOIN t.category c
        WHERE t.userId = :userId
        AND (
            (YEAR(t.date) > :startYear OR (YEAR(t.date) = :startYear AND MONTH(t.date) >= :startMonth))
        )
        AND (
            (YEAR(t.date) < :endYear OR (YEAR(t.date) = :endYear AND MONTH(t.date) <= :endMonth))
        )
        GROUP BY YEAR(t.date), MONTH(t.date)
        ORDER BY YEAR(t.date), MONTH(t.date)
    """)
    List<MonthlySummaryDto> getMonthlySummary(@Param("userId") int userId, @Param("startMonth") int startMonth, @Param("startYear") int startYear, @Param("endMonth") int endMonth, @Param("endYear") int endYear);

    Collection<Object> findByCategory_Id(int categoryId, Sort sort, Limit limit);

    Page<Transaction> findAllByUserId(int userId, Pageable pageable);

    @Query("SELECT DISTINCT t.description FROM Transaction t WHERE t.userId = :userId")
    List<String> findDistinctDescriptionsByUserId(@Param("userId") int userId);

    Page<Transaction> findAllByUserIdAndDescriptionContainingIgnoreCase(
            int userId, String description, Pageable pageable
    );

    Page<Transaction> findAllByUserIdAndCategory_Name(
            int userId, String categoryName, Pageable pageable
    );

    Page<Transaction> findAllByUserIdAndCategory_CategoryType(
            int userId, CategoryType type, Pageable pageable
    );

    @Query("""
        SELECT 
            YEAR(t.date),
            MONTH(t.date),
            SUM(CASE WHEN t.category.categoryType = com.expensetracker.api.models.CategoryType.INCOME THEN t.amount ELSE 0 END),
            SUM(CASE WHEN t.category.categoryType = com.expensetracker.api.models.CategoryType.EXPENSE THEN t.amount ELSE 0 END)
        FROM Transaction t
        WHERE t.userId = :userId
          AND t.date BETWEEN :startDate AND :endDate
        GROUP BY YEAR(t.date), MONTH(t.date)
        ORDER BY YEAR(t.date), MONTH(t.date)
    """)
    List<Object[]> getMonthlySummary(
            @Param("userId") int userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
