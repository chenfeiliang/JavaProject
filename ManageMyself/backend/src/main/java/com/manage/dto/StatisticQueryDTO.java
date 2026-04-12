package com.manage.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class StatisticQueryDTO {
    private LocalDate startDate;
    private LocalDate endDate;
}
