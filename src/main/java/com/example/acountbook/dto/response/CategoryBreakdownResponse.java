package com.example.acountbook.dto.response;

import com.example.acountbook.enums.CategoryType;

import java.math.BigDecimal;
import java.util.List;

public class CategoryBreakdownResponse {

    private int year;
    private int month;
    private CategoryType type;
    private BigDecimal totalAmount;
    private List<CategoryBreakdownItem> breakdown;

    public CategoryBreakdownResponse(int year, int month, CategoryType type,
                                     BigDecimal totalAmount, List<CategoryBreakdownItem> breakdown) {
        this.year = year;
        this.month = month;
        this.type = type;
        this.totalAmount = totalAmount;
        this.breakdown = breakdown;
    }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public CategoryType getType() { return type; }
    public void setType(CategoryType type) { this.type = type; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public List<CategoryBreakdownItem> getBreakdown() { return breakdown; }
    public void setBreakdown(List<CategoryBreakdownItem> breakdown) { this.breakdown = breakdown; }

    public static class CategoryBreakdownItem {
        private Long categoryId;
        private String categoryName;
        private BigDecimal total;
        private BigDecimal percentage;
        private long count;

        public CategoryBreakdownItem(Long categoryId, String categoryName, BigDecimal total,
                                      BigDecimal percentage, long count) {
            this.categoryId = categoryId;
            this.categoryName = categoryName;
            this.total = total;
            this.percentage = percentage;
            this.count = count;
        }

        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }
        public BigDecimal getPercentage() { return percentage; }
        public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
    }
}
