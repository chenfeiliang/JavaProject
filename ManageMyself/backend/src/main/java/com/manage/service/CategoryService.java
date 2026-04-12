package com.manage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.manage.dto.CategoryAddDTO;
import com.manage.dto.CategoryEditDTO;
import com.manage.entity.AccountCategory;
import com.manage.mapper.AccountCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final AccountCategoryMapper categoryMapper;

    public List<AccountCategory> listByType(Integer categoryType) {
        LambdaQueryWrapper<AccountCategory> wrapper = new LambdaQueryWrapper<>();
        if (categoryType != null) {
            wrapper.eq(AccountCategory::getCategoryType, categoryType);
        }
        wrapper.orderByAsc(AccountCategory::getId);
        return categoryMapper.selectList(wrapper);
    }

    public boolean add(CategoryAddDTO dto) {
        AccountCategory category = new AccountCategory();
        category.setCategoryName(dto.getCategoryName());
        category.setCategoryType(dto.getCategoryType());
        return categoryMapper.insert(category) > 0;
    }

    public boolean edit(CategoryEditDTO dto) {
        AccountCategory category = categoryMapper.selectById(dto.getId());
        if (category == null) {
            return false;
        }
        category.setCategoryName(dto.getCategoryName());
        category.setCategoryType(dto.getCategoryType());
        return categoryMapper.updateById(category) > 0;
    }

    public boolean delete(Long id) {
        return categoryMapper.deleteById(id) > 0;
    }

    public AccountCategory getById(Long id) {
        return categoryMapper.selectById(id);
    }
}
