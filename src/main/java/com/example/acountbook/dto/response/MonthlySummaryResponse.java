package com.example.acountbook.dto.response;

import java.math.BigDecimal;

public class MonthlySummaryResponse {

    private int year;
    private int month;
    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private BigDecimal netAmount;

    public MonthlySummaryResponse(int year, int month, BigDecimal incomeTotal, BigDecimal expenseTotal) {
        this.year = year;
        this.month = month;
        this.incomeTotal = incomeTotal;
        this.expenseTotal = expenseTotal;
        this.netAmount = incomeTotal.subtract(expenseTotal);
    }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public BigDecimal getIncomeTotal() { return incomeTotal; }
    public void setIncomeTotal(BigDecimal incomeTotal) { this.incomeTotal = incomeTotal; }
    public BigDecimal getExpenseTotal() { return expenseTotal; }
    public void setExpenseTotal(BigDecimal expenseTotal) { this.expenseTotal = expenseTotal; }
    public BigDecimal getNetAmount() { return netAmount; }
    public void setNetAmount(BigDecimal netAmount) { this.netAmount = netAmount; }
}
