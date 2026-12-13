package com.example.studentmanagement.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 新增与修改学生档案的请求体。性别与学籍状态以枚举名接收，非法值由校验注解拦截为 400。
 */
@Getter
@Setter
public class StudentRequest {

    @NotBlank(message = "学号不能为空")
    @Size(max = 30, message = "学号不能超过 30 个字符")
    private String studentNo;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名不能超过 50 个字符")
    private String name;

    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "MALE|FEMALE", message = "性别只能是 MALE 或 FEMALE")
    private String gender;

    @NotNull(message = "所属班级不能为空")
    private Long classId;

    @NotBlank(message = "学籍状态不能为空")
    @Pattern(regexp = "ACTIVE|SUSPENDED|WITHDRAWN", message = "学籍状态只能是 ACTIVE、SUSPENDED 或 WITHDRAWN")
    private String status;

    @Size(max = 20, message = "手机号不能超过 20 个字符")
    private String phone;

    private LocalDate enrollmentDate;

    private Long userAccountId;

    /**
     * 新增时是否自动创建并绑定登录账号（用户名=学号），缺省视为 true；
     * 显式传了 userAccountId 时不生效，编辑时忽略。
     */
    private Boolean autoCreateAccount;
}
