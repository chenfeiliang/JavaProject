package com.manage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.manage.dto.*;
import com.manage.entity.AccountCategory;
import com.manage.entity.AccountRecord;
import com.manage.mapper.AccountRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final AccountRecordMapper recordMapper;
    private final CategoryService categoryService;

    public boolean add(RecordAddDTO dto) {
        AccountCategory category = categoryService.getById(dto.getCategoryId());
        if (category == null) {
            return false;
        }
        AccountRecord record = new AccountRecord();
        record.setCategoryId(dto.getCategoryId());
        record.setAmount(dto.getAmount());
        record.setRecordDate(dto.getRecordDate());
        record.setRemark(dto.getRemark());
        return recordMapper.insert(record) > 0;
    }

    public boolean edit(RecordEditDTO dto) {
        AccountCategory category = categoryService.getById(dto.getCategoryId());
        if (category == null) {
            return false;
        }
        AccountRecord record = recordMapper.selectById(dto.getId());
        if (record == null) {
            return false;
        }
        record.setCategoryId(dto.getCategoryId());
        record.setAmount(dto.getAmount());
        record.setRecordDate(dto.getRecordDate());
        record.setRemark(dto.getRemark());
        return recordMapper.updateById(record) > 0;
    }

    public boolean delete(Long id) {
        return recordMapper.deleteById(id) > 0;
    }

    public IPage<AccountRecord> list(RecordQueryDTO dto) {
        LambdaQueryWrapper<AccountRecord> wrapper = new LambdaQueryWrapper<>();

        if (dto.getStartDate() != null) {
            wrapper.ge(AccountRecord::getRecordDate, dto.getStartDate());
        }
        if (dto.getEndDate() != null) {
            wrapper.le(AccountRecord::getRecordDate, dto.getEndDate());
        }
        if (dto.getCategoryId() != null) {
            wrapper.eq(AccountRecord::getCategoryId, dto.getCategoryId());
        }

        wrapper.orderByDesc(AccountRecord::getRecordDate, AccountRecord::getCreateTime);

        Page<AccountRecord> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return recordMapper.selectPage(page, wrapper);
    }

    public StatisticDTO getStatistic(StatisticQueryDTO dto) {
        LambdaQueryWrapper<AccountRecord> wrapper = new LambdaQueryWrapper<>();

        if (dto.getStartDate() != null) {
            wrapper.ge(AccountRecord::getRecordDate, dto.getStartDate());
        }
        if (dto.getEndDate() != null) {
            wrapper.le(AccountRecord::getRecordDate, dto.getEndDate());
        }

        List<AccountRecord> records = recordMapper.selectList(wrapper);

        StatisticDTO statistic = new StatisticDTO();
        statistic.setStartDate(dto.getStartDate());
        statistic.setEndDate(dto.getEndDate());

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (AccountRecord record : records) {
            AccountCategory category = categoryService.getById(record.getCategoryId());
            if (category != null && category.getCategoryType() == 1) {
                totalIncome = totalIncome.add(record.getAmount());
            } else {
                totalExpense = totalExpense.add(record.getAmount());
            }
        }

        statistic.setTotalIncome(totalIncome);
        statistic.setTotalExpense(totalExpense);
        statistic.setBalance(totalIncome.subtract(totalExpense));

        Map<Long, BigDecimal> categoryAmountMap = records.stream()
                .collect(Collectors.groupingBy(
                        AccountRecord::getCategoryId,
                        Collectors.reducing(BigDecimal.ZERO, AccountRecord::getAmount, BigDecimal::add)
                ));

        List<StatisticDTO.CategoryStat> categoryStats = categoryAmountMap.entrySet().stream()
                .map(entry -> {
                    StatisticDTO.CategoryStat stat = new StatisticDTO.CategoryStat();
                    stat.setCategoryId(entry.getKey());
                    AccountCategory category = categoryService.getById(entry.getKey());
                    stat.setCategoryName(category != null ? category.getCategoryName() : "未知");
                    stat.setAmount(entry.getValue());
                    stat.setType(category != null ? category.getCategoryType() : 2);
                    return stat;
                })
                .sorted((a, b) -> b.getAmount().compareTo(a.getAmount()))
                .collect(Collectors.toList());

        statistic.setCategoryStats(categoryStats);

        return statistic;
    }
}
