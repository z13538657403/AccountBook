package com.example.acountbook.dto.response;

import com.example.acountbook.enums.CategoryType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class RecordResponse {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String categoryIcon;
    private CategoryType type;
    private BigDecimal amount;
    private String description;
    private LocalDate recordDate;
    private Instant createdAt;

    public RecordResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategoryIcon() { return categoryIcon; }
    public void setCategoryIcon(String categoryIcon) { this.categoryIcon = categoryIcon; }
    public CategoryType getType() { return type; }
    public void setType(CategoryType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
