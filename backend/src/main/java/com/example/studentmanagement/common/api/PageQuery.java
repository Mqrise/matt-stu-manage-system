package com.example.studentmanagement.common.api;

import com.example.studentmanagement.common.exception.InvalidParameterException;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Locale;
import java.util.Map;

/**
 * 列表接口共用的分页与排序参数：page 从 1 开始，size 默认 20、上限 100；
 * sort 为排序字段（各接口按白名单校验），order 取 asc 或 desc，缺省按 id 升序。
 */
@Getter
@Setter
public class PageQuery {

    @Min(value = 1, message = "page 必须大于等于 1")
    private int page = 1;

    @Min(value = 1, message = "size 必须大于等于 1")
    @Max(value = 100, message = "size 不能大于 100")
    private int size = 20;

    /** 排序字段，中文名即接口字段名；是否可用由各列表接口的白名单决定。 */
    private String sort;

    /** 排序方向：asc 或 desc，缺省 asc。 */
    private String order;

    /**
     * 解析排序方向：未传 order 时按升序，非法值抛 400。
     */
    public boolean resolveAscending() {
        String value = order == null ? "" : order.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty() || "asc".equals(value)) {
            return true;
        }
        if ("desc".equals(value)) {
            return false;
        }
        throw new InvalidParameterException("请求参数不合法", Map.of("order", "排序方向只能是 asc 或 desc"));
    }
}
