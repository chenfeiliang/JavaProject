package com.manage.controller;

import com.manage.common.Result;
import com.manage.dto.StatisticDTO;
import com.manage.dto.StatisticQueryDTO;
import com.manage.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class StatisticController {

    private final RecordService recordService;

    @GetMapping("/statistic")
    public Result<StatisticDTO> statistic(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        StatisticQueryDTO dto = new StatisticQueryDTO();
        if (startDate != null && !startDate.isEmpty()) {
            dto.setStartDate(LocalDate.parse(startDate, formatter));
        }
        if (endDate != null && !endDate.isEmpty()) {
            dto.setEndDate(LocalDate.parse(endDate, formatter));
        }
        StatisticDTO statistic = recordService.getStatistic(dto);
        return Result.success(statistic);
    }
}
