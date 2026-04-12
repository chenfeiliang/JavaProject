package com.manage.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class StatisticDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private List<CategoryStat> categoryStats;

    @Data
    public static class CategoryStat {
        private Long categoryId;
        private String categoryName;
        private Integer type;
        private BigDecimal amount;
    }
}
