package com.manage.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CategoryEditDTO {
    @NotNull(message = "分类ID不能为空")
    private Long id;

    @NotBlank(message = "分类名称不能为空")
    private String categoryName;

    @NotNull(message = "分类类型不能为空")
    private Integer categoryType;
}
