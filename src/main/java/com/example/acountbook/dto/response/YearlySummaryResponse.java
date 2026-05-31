package com.example.acountbook.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class YearlySummaryResponse {

    private int year;
    private List<MonthlySummaryResponse> months;
    private BigDecimal yearlyIncomeTotal;
    private BigDecimal yearlyExpenseTotal;
    private BigDecimal yearlyNetAmount;

    public YearlySummaryResponse(int year, List<MonthlySummaryResponse> months) {
        this.year = year;
        this.months = months;
        this.yearlyIncomeTotal = months.stream()
                .map(MonthlySummaryResponse::getIncomeTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.yearlyExpenseTotal = months.stream()
                .map(MonthlySummaryResponse::getExpenseTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.yearlyNetAmount = yearlyIncomeTotal.subtract(yearlyExpenseTotal);
    }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public List<MonthlySummaryResponse> getMonths() { return months; }
    public void setMonths(List<MonthlySummaryResponse> months) { this.months = months; }
    public BigDecimal getYearlyIncomeTotal() { return yearlyIncomeTotal; }
    public void setYearlyIncomeTotal(BigDecimal yearlyIncomeTotal) { this.yearlyIncomeTotal = yearlyIncomeTotal; }
    public BigDecimal getYearlyExpenseTotal() { return yearlyExpenseTotal; }
    public void setYearlyExpenseTotal(BigDecimal yearlyExpenseTotal) { this.yearlyExpenseTotal = yearlyExpenseTotal; }
    public BigDecimal getYearlyNetAmount() { return yearlyNetAmount; }
    public void setYearlyNetAmount(BigDecimal yearlyNetAmount) { this.yearlyNetAmount = yearlyNetAmount; }
}
