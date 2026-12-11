package com.example.studentmanagement.common.api;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 列表接口共用的分页参数：page 从 1 开始，size 默认 20、上限 100。
 */
@Getter
@Setter
public class PageQuery {

    @Min(value = 1, message = "page 必须大于等于 1")
    private int page = 1;

    @Min(value = 1, message = "size 必须大于等于 1")
    @Max(value = 100, message = "size 不能大于 100")
    private int size = 20;
}
