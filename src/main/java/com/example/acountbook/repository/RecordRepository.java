package com.example.acountbook.repository;

import com.example.acountbook.entity.Record;
import com.example.acountbook.enums.CategoryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecordRepository extends JpaRepository<Record, Long> {

    Optional<Record> findByIdAndUserId(Long id, Long userId);

    Page<Record> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT r FROM Record r WHERE r.user.id = :userId " +
           "AND (:type IS NULL OR r.type = :type) " +
           "AND (:categoryId IS NULL OR r.category.id = :categoryId) " +
           "AND (:startDate IS NULL OR r.recordDate >= :startDate) " +
           "AND (:endDate IS NULL OR r.recordDate <= :endDate) " +
           "ORDER BY r.recordDate DESC, r.createdAt DESC")
    Page<Record> findFiltered(@Param("userId") Long userId,
                              @Param("type") CategoryType type,
                              @Param("categoryId") Long categoryId,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate,
                              Pageable pageable);

    @Query("SELECT COALESCE(SUM(CASE WHEN r.type = 'INCOME' THEN r.amount ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN r.type = 'EXPENSE' THEN r.amount ELSE 0 END), 0) " +
           "FROM Record r WHERE r.user.id = :userId " +
           "AND r.recordDate >= :startDate AND r.recordDate <= :endDate")
    List<Object[]> sumByTypeInDateRange(@Param("userId") Long userId,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT FUNCTION('TO_CHAR', r.recordDate, 'YYYY-MM'), " +
           "COALESCE(SUM(CASE WHEN r.type = 'INCOME' THEN r.amount ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN r.type = 'EXPENSE' THEN r.amount ELSE 0 END), 0) " +
           "FROM Record r WHERE r.user.id = :userId " +
           "AND r.recordDate >= :startDate AND r.recordDate <= :endDate " +
           "GROUP BY FUNCTION('TO_CHAR', r.recordDate, 'YYYY-MM') " +
           "ORDER BY FUNCTION('TO_CHAR', r.recordDate, 'YYYY-MM')")
    List<Object[]> monthlySummaryByYear(@Param("userId") Long userId,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT r.category.name, r.category.id, SUM(r.amount), COUNT(r) " +
           "FROM Record r WHERE r.user.id = :userId " +
           "AND r.type = :type " +
           "AND r.recordDate >= :startDate AND r.recordDate <= :endDate " +
           "GROUP BY r.category.name, r.category.id " +
           "ORDER BY SUM(r.amount) DESC")
    List<Object[]> categoryBreakdown(@Param("userId") Long userId,
                                     @Param("type") CategoryType type,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);

    void deleteAllByUserId(Long userId);
}
