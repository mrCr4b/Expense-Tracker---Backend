package com.expensetracker.api.repositories;

import com.expensetracker.api.models.Category;
import com.expensetracker.api.models.CategoryType;
import com.expensetracker.api.models.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findAllByUserId(Integer userId);
    Page<Category> findAllByUserId(int userId, Pageable pageable);

    @Query("SELECT DISTINCT t.name FROM Category t WHERE t.userId = :userId")
    List<String> findDistinctNameByUserId(@Param("userId") int userId);

    Page<Category> findAllByUserIdAndName(
            int userId, String categoryName, Pageable pageable
    );

    Page<Category> findAllByUserIdAndCategoryType(
            int userId, CategoryType type, Pageable pageable
    );

    boolean existsByUserIdAndNameIgnoreCaseAndCategoryType(
            int userId,
            String name,
            CategoryType categoryType
    );
}
