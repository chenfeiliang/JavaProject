package com.manage.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class RecordQueryDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer categoryType;
    private Long categoryId;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
