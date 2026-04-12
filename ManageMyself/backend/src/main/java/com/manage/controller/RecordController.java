package com.manage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.manage.common.Result;
import com.manage.dto.*;
import com.manage.entity.AccountRecord;
import com.manage.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/account/record")
@RequiredArgsConstructor
@Validated
public class RecordController {

    private final RecordService recordService;

    @PostMapping("/add")
    public Result<Void> add(@Validated @RequestBody RecordAddDTO dto) {
        boolean success = recordService.add(dto);
        return success ? Result.success() : Result.fail("添加记账失败，分类不存在");
    }

    @PutMapping("/edit")
    public Result<Void> edit(@Validated @RequestBody RecordEditDTO dto) {
        boolean success = recordService.edit(dto);
        return success ? Result.success() : Result.fail("编辑记账失败，分类不存在或记录不存在");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = recordService.delete(id);
        return success ? Result.success() : Result.fail("删除记账失败");
    }

    @GetMapping("/list")
    public Result<IPage<AccountRecord>> list(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer categoryType,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        RecordQueryDTO dto = new RecordQueryDTO();
        if (startDate != null && !startDate.isEmpty()) {
            dto.setStartDate(LocalDate.parse(startDate, formatter));
        }
        if (endDate != null && !endDate.isEmpty()) {
            dto.setEndDate(LocalDate.parse(endDate, formatter));
        }
        dto.setCategoryType(categoryType);
        dto.setCategoryId(categoryId);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        IPage<AccountRecord> page = recordService.list(dto);
        return Result.success(page);
    }
}
