-- 学生档案表：只保存当前班级，学号全局唯一；user_account_id 关联可选登录账号。
CREATE TABLE student (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    student_no      VARCHAR(30) NOT NULL,
    name            VARCHAR(50) NOT NULL,
    gender          VARCHAR(10) NOT NULL,
    class_id        BIGINT      NOT NULL,
    status          VARCHAR(20) NOT NULL,
    phone           VARCHAR(20) NULL,
    enrollment_date DATE        NULL,
    user_account_id BIGINT      NULL,
    deleted         TINYINT     NOT NULL DEFAULT 0,
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_student_no (student_no),
    KEY idx_student_class_id (class_id),
    KEY idx_student_user_account_id (user_account_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;
