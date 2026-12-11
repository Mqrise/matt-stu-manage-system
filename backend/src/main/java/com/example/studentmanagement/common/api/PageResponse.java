package com.example.studentmanagement.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 列表接口统一的分页响应：total 为总记录数，page 从 1 开始。
 */
public record PageResponse<T>(long total, long page, long size, List<T> records) {

    public static <T> PageResponse<T> from(IPage<T> page) {
        return new PageResponse<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getRecords());
    }
}
