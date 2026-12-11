-- 课程模板：管理员维护，课程编号全局唯一，学分保留一位小数。
CREATE TABLE course (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    code       VARCHAR(30)   NOT NULL,
    name       VARCHAR(100)  NOT NULL,
    credits    DECIMAL(3, 1) NOT NULL,
    deleted    TINYINT       NOT NULL DEFAULT 0,
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (code)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;
