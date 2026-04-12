package com.manage.controller;

import com.manage.common.Result;
import com.manage.dto.CategoryAddDTO;
import com.manage.dto.CategoryEditDTO;
import com.manage.entity.AccountCategory;
import com.manage.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/account/category")
@RequiredArgsConstructor
@Validated
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping("/add")
    public Result<Void> add(@Validated @RequestBody CategoryAddDTO dto) {
        boolean success = categoryService.add(dto);
        return success ? Result.success() : Result.fail("添加分类失败");
    }

    @PutMapping("/edit")
    public Result<Void> edit(@Validated @RequestBody CategoryEditDTO dto) {
        boolean success = categoryService.edit(dto);
        return success ? Result.success() : Result.fail("编辑分类失败");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = categoryService.delete(id);
        return success ? Result.success() : Result.fail("删除分类失败");
    }

    @GetMapping("/list")
    public Result<List<AccountCategory>> list(@RequestParam(required = false) Integer categoryType) {
        List<AccountCategory> list = categoryService.listByType(categoryType);
        return Result.success(list);
    }
}
