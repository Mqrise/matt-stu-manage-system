package com.example.studentmanagement.user;

import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.api.PageQuery;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户账号列表查询参数：在通用分页参数上追加关键字（模糊匹配用户名或姓名）与角色筛选。
 */
@Getter
@Setter
public class UserAccountQuery extends PageQuery {

    private String keyword;

    /** 按角色筛选，供前端教师下拉等场景使用。 */
    private Role role;
}
