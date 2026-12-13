package com.example.studentmanagement.user;

import com.example.studentmanagement.auth.Role;
import com.example.studentmanagement.common.api.PageQuery;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户账号列表查询参数：在通用分页参数上追加关键字（模糊匹配用户名或姓名）、角色筛选
 * 与「只看未绑定学生档案的账号」开关。
 */
@Getter
@Setter
public class UserAccountQuery extends PageQuery {

    private String keyword;

    /** 按角色筛选，供前端教师下拉等场景使用。 */
    private Role role;

    /** 为 true 时只返回未被任何未删除学生档案引用的账号，通常与 role=STUDENT 搭配。 */
    private Boolean unbound;
}
