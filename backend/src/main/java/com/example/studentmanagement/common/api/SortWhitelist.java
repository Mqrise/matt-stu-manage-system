package com.example.studentmanagement.common.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.example.studentmanagement.common.exception.InvalidParameterException;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 列表排序白名单：sort 只接受接口声明的字段，order 只接受 asc/desc，
 * 未传 sort 时按 id 升序；非法值抛 400（INVALID_PARAMETER）。
 */
public final class SortWhitelist {

    private SortWhitelist() {
    }

    public static <T> void apply(LambdaQueryWrapper<T> wrapper,
                                 PageQuery query,
                                 Map<String, SFunction<T, ?>> allowedSorts,
                                 SFunction<T, ?> idColumn) {
        boolean ascending = query.resolveAscending();
        String sort = StringUtils.hasText(query.getSort()) ? query.getSort().trim() : null;
        if (sort == null) {
            wrapper.orderByAsc(idColumn);
            return;
        }
        SFunction<T, ?> column = allowedSorts.get(sort);
        if (column == null) {
            throw new InvalidParameterException("请求参数不合法", Map.of("sort", "不支持的排序字段"));
        }
        wrapper.orderBy(true, ascending, column);
    }
}
