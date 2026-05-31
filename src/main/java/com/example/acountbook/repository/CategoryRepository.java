package com.example.acountbook.repository;

import com.example.acountbook.entity.Category;
import com.example.acountbook.enums.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT c FROM Category c WHERE c.isDefault = true OR c.user.id = :userId ORDER BY c.type, c.sortOrder")
    List<Category> findAllAccessibleByUser(@Param("userId") Long userId);

    @Query("SELECT c FROM Category c WHERE (c.isDefault = true OR c.user.id = :userId) AND c.type = :type ORDER BY c.sortOrder")
    List<Category> findAllAccessibleByUserAndType(@Param("userId") Long userId, @Param("type") CategoryType type);

    Optional<Category> findByIdAndUserId(Long id, Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);
}
